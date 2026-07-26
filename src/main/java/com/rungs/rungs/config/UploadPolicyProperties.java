package com.rungs.rungs.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rungs.upload")
public record UploadPolicyProperties(
		long maxSizeBytes,
		List<String> allowedExtensions,
		List<String> allowedContentTypes,
		List<String> allowedProfiles) {
}
