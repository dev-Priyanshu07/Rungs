package com.rungs.rungs.upload;

import com.rungs.rungs.config.UploadPolicyProperties;
import com.rungs.rungs.upload.UploadDtos.CreateUploadRequest;
import com.rungs.rungs.web.ApiException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Cheap pre-rejection of obvious junk. Every value checked here is a client claim, so
 * passing this says nothing about the file itself - ground truth comes from the probe.
 */
@Component
public class UploadPolicy {

	private final UploadPolicyProperties properties;

	public UploadPolicy(UploadPolicyProperties properties) {
		this.properties = properties;
	}

	public void validate(CreateUploadRequest request) {
		String filename = request.filename();
		if (filename.contains("/") || filename.contains("\\") || filename.contains("\0")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_FILENAME",
					"Filename must not contain path separators.");
		}

		String extension = extensionOf(filename);
		if (!properties.allowedExtensions().contains(extension)) {
			throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_EXTENSION",
					"Extension '" + extension + "' is not supported.",
					Map.of("allowedExtensions", properties.allowedExtensions()));
		}

		if (!properties.allowedContentTypes().contains(request.contentType())) {
			throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_CONTENT_TYPE",
					"Content type '" + request.contentType() + "' is not supported.",
					Map.of("allowedContentTypes", properties.allowedContentTypes()));
		}

		if (request.sizeBytes() > properties.maxSizeBytes()) {
			throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "FILE_TOO_LARGE",
					"Declared size " + request.sizeBytes() + " exceeds the maximum of " + properties.maxSizeBytes()
							+ " bytes.",
					Map.of("maxSizeBytes", properties.maxSizeBytes()));
		}

		if (!properties.allowedProfiles().contains(request.profile())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "UNKNOWN_PROFILE",
					"Profile '" + request.profile() + "' is not known.",
					Map.of("allowedProfiles", properties.allowedProfiles()));
		}
	}

	public long maxSizeBytes() {
		return properties.maxSizeBytes();
	}

	/** Strips path separators, control characters and odd Unicode before the name reaches a storage key. */
	public String sanitizeFilename(String filename) {
		String normalized = Normalizer.normalize(filename, Normalizer.Form.NFC)
				.replaceAll("[\\p{Cntrl}]", "")
				.replaceAll("[^A-Za-z0-9._-]", "_");
		return normalized.length() > 200 ? normalized.substring(normalized.length() - 200) : normalized;
	}

	private static String extensionOf(String filename) {
		int dot = filename.lastIndexOf('.');
		return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
	}
}
