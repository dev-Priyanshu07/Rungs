package com.rungs.rungs.web;

import org.slf4j.MDC;

public final class TraceId {

	public static final String MDC_KEY = "traceId";

	public static final String HEADER = "X-Trace-Id";

	private TraceId() {
	}

	/** Current request's trace id, persisted onto jobs and tasks so worker logs can be joined later. */
	public static String current() {
		return MDC.get(MDC_KEY);
	}
}
