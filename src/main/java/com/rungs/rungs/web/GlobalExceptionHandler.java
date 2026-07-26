package com.rungs.rungs.web;

import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Extends Spring's own handler so framework exceptions keep their correct status - a
 * plain catch-all on Exception would turn every 404 and 405 into a 500 - while still
 * rendering every response in the ApiError shape.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ApiException.class)
	ResponseEntity<ApiError> handleApiException(ApiException ex) {
		// Rejections are expected traffic, not faults - log them, but not as errors.
		log.warn("Rejected request: {} {} - {}", ex.getStatus().value(), ex.getCode(), ex.getMessage());
		return ResponseEntity.status(ex.getStatus())
				.body(new ApiError(ex.getCode(), ex.getMessage(), TraceId.current(), ex.getDetails()));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiError> handleUnexpected(Exception ex) {
		log.error("Unhandled exception", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ApiError("INTERNAL_ERROR", "Unexpected error.", TraceId.current(), Map.of()));
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, Object> fields = ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(error -> error.getField(),
						error -> error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage(),
						(first, second) -> first));
		return ResponseEntity.status(status)
				.body(new ApiError("VALIDATION_FAILED", "Request validation failed.", TraceId.current(), fields));
	}

	/** Every exception Spring itself handles funnels through here, so all of them get the ApiError shape. */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode statusCode, WebRequest request) {
		HttpStatus status = HttpStatus.resolve(statusCode.value());
		String code = status == null ? "REQUEST_FAILED" : status.name();
		log.warn("Request failed: {} {} - {}", statusCode.value(), code, ex.getMessage());
		return ResponseEntity.status(statusCode)
				.headers(headers)
				.body(new ApiError(code, ex.getMessage(), TraceId.current(), Map.of()));
	}
}
