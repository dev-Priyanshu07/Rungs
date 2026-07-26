package com.rungs.rungs.upload;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "uploads")
public class Upload {

	@Id
	private UUID id;

	@Column(name = "tenant_id", nullable = false)
	private UUID tenantId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(nullable = false)
	private String filename;

	/** Client claim. Never trusted for anything beyond cheap pre-rejection. */
	@Column(name = "declared_content_type", nullable = false)
	private String declaredContentType;

	/** Client claim. See above. */
	@Column(name = "declared_size_bytes", nullable = false)
	private long declaredSizeBytes;

	@Column(name = "requested_profile", nullable = false)
	private String requestedProfile;

	@Column(name = "storage_bucket", nullable = false)
	private String storageBucket;

	@Column(name = "storage_key", nullable = false)
	private String storageKey;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private UploadStatus status;

	/** Ground truth, from HeadObject. Null until the upload is confirmed. */
	@Column(name = "actual_size_bytes")
	private Long actualSizeBytes;

	private String etag;

	@Column(name = "version_id")
	private String versionId;

	@Column(name = "presign_expires_at", nullable = false)
	private Instant presignExpiresAt;

	@Column(name = "trace_id")
	private String traceId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Upload() {
	}

	public Upload(UUID id, UUID tenantId, UUID userId, String filename, String declaredContentType,
			long declaredSizeBytes, String requestedProfile, String storageBucket, String storageKey,
			Instant presignExpiresAt, String traceId, Instant now) {
		this.id = id;
		this.tenantId = tenantId;
		this.userId = userId;
		this.filename = filename;
		this.declaredContentType = declaredContentType;
		this.declaredSizeBytes = declaredSizeBytes;
		this.requestedProfile = requestedProfile;
		this.storageBucket = storageBucket;
		this.storageKey = storageKey;
		this.status = UploadStatus.PENDING;
		this.presignExpiresAt = presignExpiresAt;
		this.traceId = traceId;
		this.createdAt = now;
		this.updatedAt = now;
	}

	public void markUploaded(long actualSizeBytes, String etag, String versionId, Instant now) {
		this.status = UploadStatus.UPLOADED;
		this.actualSizeBytes = actualSizeBytes;
		this.etag = etag;
		this.versionId = versionId;
		this.updatedAt = now;
	}

	public UUID getId() {
		return id;
	}

	public UUID getTenantId() {
		return tenantId;
	}

	public UUID getUserId() {
		return userId;
	}

	public String getFilename() {
		return filename;
	}

	public String getDeclaredContentType() {
		return declaredContentType;
	}

	public long getDeclaredSizeBytes() {
		return declaredSizeBytes;
	}

	public String getRequestedProfile() {
		return requestedProfile;
	}

	public String getStorageBucket() {
		return storageBucket;
	}

	public String getStorageKey() {
		return storageKey;
	}

	public UploadStatus getStatus() {
		return status;
	}

	public Long getActualSizeBytes() {
		return actualSizeBytes;
	}

	public String getEtag() {
		return etag;
	}

	public String getVersionId() {
		return versionId;
	}

	public Instant getPresignExpiresAt() {
		return presignExpiresAt;
	}

	public String getTraceId() {
		return traceId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
