package com.rungs.rungs.upload;

import com.rungs.rungs.event.UploadCompleted;
import com.rungs.rungs.job.Job;
import com.rungs.rungs.job.JobRepository;
import com.rungs.rungs.outbox.OutboxEvent;
import com.rungs.rungs.outbox.OutboxRepository;
import com.rungs.rungs.storage.ObjectStore;
import com.rungs.rungs.task.Task;
import com.rungs.rungs.task.TaskRepository;
import com.rungs.rungs.task.TaskStatus;
import com.rungs.rungs.task.TaskType;
import com.rungs.rungs.upload.UploadDtos.CompleteUploadResponse;
import com.rungs.rungs.upload.UploadDtos.CreateUploadRequest;
import com.rungs.rungs.upload.UploadDtos.CreateUploadResponse;
import com.rungs.rungs.upload.UploadDtos.UploadView;
import com.rungs.rungs.web.ApiException;
import com.rungs.rungs.web.TraceId;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class UploadService {

	private static final Logger log = LoggerFactory.getLogger(UploadService.class);

	private static final int PROBE_PRIORITY = 10;

	private static final int MAX_ATTEMPTS = 3;

	private final UploadRepository uploads;
	private final JobRepository jobs;
	private final TaskRepository tasks;
	private final OutboxRepository outbox;
	private final ObjectStore objectStore;
	private final UploadPolicy policy;
	private final ObjectMapper objectMapper;

	public UploadService(UploadRepository uploads, JobRepository jobs, TaskRepository tasks, OutboxRepository outbox,
			ObjectStore objectStore, UploadPolicy policy, ObjectMapper objectMapper) {
		this.uploads = uploads;
		this.jobs = jobs;
		this.tasks = tasks;
		this.outbox = outbox;
		this.objectStore = objectStore;
		this.policy = policy;
		this.objectMapper = objectMapper;
	}

	@Transactional
	public CreateUploadResponse create(CreateUploadRequest request, UUID tenantId, UUID userId) {
		policy.validate(request);

		UUID uploadId = UUID.randomUUID();
		String key = "sources/%s/%s/%s".formatted(tenantId, uploadId, policy.sanitizeFilename(request.filename()));

		ObjectStore.PresignedUpload presigned = objectStore.presignPut(key, request.contentType());

		uploads.save(new Upload(uploadId, tenantId, userId, request.filename(), request.contentType(),
				request.sizeBytes(), request.profile(), objectStore.bucket(), key, presigned.expiresAt(),
				TraceId.current(), Instant.now()));

		// Never log presigned URLs: they are credentials.
		log.info("Upload created: id={} tenant={} key={} declaredSize={} expiresAt={}", uploadId, tenantId, key,
				request.sizeBytes(), presigned.expiresAt());

		return new CreateUploadResponse(uploadId, presigned.url(), "PUT",
				Map.of("Content-Type", request.contentType()), presigned.expiresAt());
	}

	/**
	 * Confirms the upload and starts the pipeline. Idempotent: clients retry this, and the
	 * unique constraint on jobs.upload_id is what makes a duplicate call harmless.
	 */
	@Transactional
	public CompletionOutcome complete(UUID uploadId, UUID tenantId) {
		Upload upload = find(uploadId, tenantId);

		if (upload.getStatus() == UploadStatus.UPLOADED) {
			Job existing = jobs.findByUploadId(uploadId)
					.orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
							"Upload is complete but has no job."));
			log.info("Upload already complete, replaying job: uploadId={} jobId={}", uploadId, existing.getId());
			return new CompletionOutcome(response(existing), false);
		}

		if (upload.getStatus() != UploadStatus.PENDING) {
			throw new ApiException(HttpStatus.CONFLICT, "INVALID_UPLOAD_STATE",
					"Upload is in state " + upload.getStatus() + ".");
		}

		ObjectStore.StoredObject stored = objectStore.head(upload.getStorageKey())
				.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "OBJECT_NOT_FOUND",
						"No object was stored for this upload."));

		if (stored.sizeBytes() == 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "The stored object is empty.");
		}
		if (stored.sizeBytes() > policy.maxSizeBytes()) {
			throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "FILE_TOO_LARGE",
					"Stored size " + stored.sizeBytes() + " exceeds the maximum of " + policy.maxSizeBytes()
							+ " bytes.",
					Map.of("maxSizeBytes", policy.maxSizeBytes()));
		}

		log.info("Upload confirmed: id={} storedSize={} declaredSize={} etag={}", uploadId, stored.sizeBytes(),
				upload.getDeclaredSizeBytes(), stored.etag());

		Instant now = Instant.now();
		String traceId = TraceId.current();

		upload.markUploaded(stored.sizeBytes(), stored.etag(), stored.versionId(), now);

		Job job = jobs.save(new Job(UUID.randomUUID(), upload.getId(), tenantId, upload.getRequestedProfile(),
				upload.getStorageBucket(), upload.getStorageKey(), stored.versionId(), stored.sizeBytes(), traceId,
				now));

		// Higher priority than transcodes: the probe is short and everything else waits on it.
		tasks.save(new Task(UUID.randomUUID(), job.getId(), tenantId, TaskType.PROBE, TaskStatus.QUEUED,
				PROBE_PRIORITY, true, "{}", 0, MAX_ATTEMPTS, traceId, now));

		UploadCompleted event = new UploadCompleted(upload.getId(), tenantId, upload.getUserId(),
				upload.getStorageBucket(), upload.getStorageKey(), stored.versionId(), stored.sizeBytes(),
				upload.getRequestedProfile(), traceId, now);
		outbox.save(new OutboxEvent("upload", upload.getId(), UploadCompleted.TOPIC, upload.getId().toString(),
				objectMapper.writeValueAsString(event), traceId, now));

		log.info("Job created: jobId={} uploadId={} status={} probeTask=QUEUED outboxEvent={}", job.getId(), uploadId,
				job.getStatus(), UploadCompleted.TOPIC);

		return new CompletionOutcome(response(job), true);
	}

	@Transactional(readOnly = true)
	public UploadView view(UUID uploadId, UUID tenantId) {
		Upload upload = find(uploadId, tenantId);
		UUID jobId = jobs.findByUploadId(uploadId).map(Job::getId).orElse(null);
		log.debug("Upload viewed: id={} status={} jobId={}", uploadId, upload.getStatus(), jobId);
		return new UploadView(upload.getId(), upload.getStatus(), upload.getFilename(), upload.getStorageKey(),
				upload.getDeclaredSizeBytes(), upload.getActualSizeBytes(), upload.getEtag(),
				upload.getPresignExpiresAt(), upload.getCreatedAt(), jobId);
	}

	private Upload find(UUID uploadId, UUID tenantId) {
		Upload upload = uploads.findById(uploadId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "UPLOAD_NOT_FOUND", "Upload not found."));
		// 404 rather than 403, so ids cannot be probed for existence across tenants.
		if (!upload.getTenantId().equals(tenantId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "UPLOAD_NOT_FOUND", "Upload not found.");
		}
		return upload;
	}

	private static CompleteUploadResponse response(Job job) {
		return new CompleteUploadResponse(job.getId(), job.getStatus().name(), "/v1/jobs/" + job.getId());
	}

	public record CompletionOutcome(CompleteUploadResponse response, boolean newlyCreated) {
	}
}
