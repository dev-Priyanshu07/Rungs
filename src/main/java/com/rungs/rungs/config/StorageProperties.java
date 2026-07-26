package com.rungs.rungs.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rungs.storage")
public record StorageProperties(
		String endpoint,
		String region,
		String bucket,
		String accessKey,
		String secretKey,
		boolean pathStyleAccess,
		Duration presignTtl) {
}
