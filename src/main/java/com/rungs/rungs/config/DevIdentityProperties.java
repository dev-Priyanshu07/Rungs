package com.rungs.rungs.config;

import java.util.UUID;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Stand-in for the authenticated principal until auth lands. Every place that reads this
 * is a place that will later read the JWT claims instead.
 */
@ConfigurationProperties(prefix = "rungs.dev")
public record DevIdentityProperties(UUID tenantId, UUID userId) {
}
