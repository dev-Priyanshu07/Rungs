package com.rungs.rungs.upload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class UploadDtos {

	private UploadDtos() {
	}

	/** Everything here is a client claim; see UploadPolicy for what we do with it. */
	public record CreateUploadRequest(
			@NotBlank @Size(max = 255) String filename,
			@NotBlank String contentType,
			@Positive long sizeBytes,
			@NotBlank String profile) {
	}

	public record CreateUploadResponse(
			UUID uploadId,
			String uploadUrl,
			String method,
			Map<String, String> headers,
			Instant expiresAt) {
	}

	public record CompleteUploadResponse(UUID jobId, String status, String statusUrl) {
	}

	public record UploadView(
			UUID uploadId,
			UploadStatus status,
			String filename,
			String storageKey,
			long declaredSizeBytes,
			Long actualSizeBytes,
			String etag,
			Instant presignExpiresAt,
			Instant createdAt,
			UUID jobId) {
	}
}
