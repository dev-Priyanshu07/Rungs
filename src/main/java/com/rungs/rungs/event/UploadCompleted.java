package com.rungs.rungs.event;

import java.time.Instant;
import java.util.UUID;

public record UploadCompleted(
		UUID uploadId,
		UUID tenantId,
		UUID userId,
		String bucket,
		String key,
		String versionId,
		long sizeBytes,
		String requestedProfile,
		String traceId,
		Instant occurredAt) {

	public static final String T  OPIC = "rungs.upload.completed";
}
