package com.rungs.rungs.web;

import com.rungs.rungs.config.DevIdentityProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Resolves the tenant and user for a request. Auth is out of scope for now, so this reads a
 * configured dev principal, optionally overridden per request by a header. When JWTs land,
 * only this class changes.
 */
@Component
public class CallerIdentity {

	private final DevIdentityProperties dev;

	public CallerIdentity(DevIdentityProperties dev) {
		this.dev = dev;
	}

	public UUID tenantId(HttpServletRequest request) {
		return header(request, "X-Dev-Tenant-Id", dev.tenantId());
	}

	public UUID userId(HttpServletRequest request) {
		return header(request, "X-Dev-User-Id", dev.userId());
	}

	private static UUID header(HttpServletRequest request, String name, UUID fallback) {
		String value = request.getHeader(name);
		if (value == null || value.isBlank()) {
			return fallback;
		}
		try {
			return UUID.fromString(value);
		}
		catch (IllegalArgumentException ex) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IDENTITY_HEADER",
					name + " is not a valid UUID.");
		}
	}
}
