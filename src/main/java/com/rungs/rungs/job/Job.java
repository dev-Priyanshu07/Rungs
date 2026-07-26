package com.rungs.rungs.job;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Only the columns the ingestion layer writes are mapped. Probe metadata and output URLs
 * exist in the schema but are populated by later milestones.
 */
@Entity
@Table(name = "jobs")
public class Job {

	@Id
	private UUID id;

	@Column(name = "upload_id", nullable = false, unique = true)
	private UUID uploadId;

	@Column(name = "tenant_id", nullable = false)
	private UUID tenantId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobStatus status;

	@Column(nullable = false)
	private String profile;

	@Column(name = "source_bucket", nullable = false)
	private String sourceBucket;

	@Column(name = "source_key", nullable = false)
	private String sourceKey;

	@Column(name = "source_version_id")
	private String sourceVersionId;

	@Column(name = "source_size_bytes", nullable = false)
	private long sourceSizeBytes;

	@Column(name = "trace_id")
	private String traceId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Job() {
	}

	public Job(UUID id, UUID uploadId, UUID tenantId, String profile, String sourceBucket, String sourceKey,
			String sourceVersionId, long sourceSizeBytes, String traceId, Instant now) {
		this.id = id;
		this.uploadId = uploadId;
		this.tenantId = tenantId;
		this.status = JobStatus.PROBING;
		this.profile = profile;
		this.sourceBucket = sourceBucket;
		this.sourceKey = sourceKey;
		this.sourceVersionId = sourceVersionId;
		this.sourceSizeBytes = sourceSizeBytes;
		this.traceId = traceId;
		this.createdAt = now;
		this.updatedAt = now;
	}

	public UUID getId() {
		return id;
	}

	public UUID getUploadId() {
		return uploadId;
	}

	public UUID getTenantId() {
		return tenantId;
	}

	public JobStatus getStatus() {
		return status;
	}

	public String getProfile() {
		return profile;
	}

	public String getSourceKey() {
		return sourceKey;
	}

	public long getSourceSizeBytes() {
		return sourceSizeBytes;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
