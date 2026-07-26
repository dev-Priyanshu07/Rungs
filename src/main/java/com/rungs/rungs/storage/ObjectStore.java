package com.rungs.rungs.storage;

import java.time.Instant;
import java.util.Optional;

/**
 * The server's only contact with object storage. Deliberately limited to metadata and URL
 * signing: no method here reads or writes object content, which keeps invariant #1
 * ("bytes never enter the control plane") verifiable by inspection.
 */
public interface ObjectStore {

	String bucket();

	PresignedUpload presignPut(String key, String contentType);

	Optional<StoredObject> head(String key);

	record PresignedUpload(String url, Instant expiresAt) {
	}

	record StoredObject(long sizeBytes, String etag, String versionId) {
	}
}
