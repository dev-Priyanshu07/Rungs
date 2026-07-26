package com.rungs.rungs.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Establishes the trace id for the request and logs its outcome. Every log line emitted
 * downstream carries the same id, which is what lets one request be followed end to end.
 */
@Component
public class TraceIdFilter extends OncePerRequestFilter {

	private static final Logger log = LoggerFactory.getLogger(TraceIdFilter.class);

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String traceId = request.getHeader(TraceId.HEADER);
		if (traceId == null || traceId.isBlank()) {
			traceId = UUID.randomUUID().toString();
		}

		MDC.put(TraceId.MDC_KEY, traceId);
		response.setHeader(TraceId.HEADER, traceId);

		long startedAt = System.nanoTime();
		try {
			chain.doFilter(request, response);
		}
		finally {
			long millis = (System.nanoTime() - startedAt) / 1_000_000;
			String line = "{} {} -> {} ({} ms)";
			Object[] args = { request.getMethod(), path(request), response.getStatus(), millis };
			// Swagger, actuator and static assets are noise at INFO.
			if (isApiRequest(request)) {
				log.info(line, args);
			}
			else {
				log.debug(line, args);
			}
			MDC.remove(TraceId.MDC_KEY);
		}
	}

	private static boolean isApiRequest(HttpServletRequest request) {
		return request.getRequestURI().startsWith("/v1/");
	}

	private static String path(HttpServletRequest request) {
		String query = request.getQueryString();
		return query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
	}
}
