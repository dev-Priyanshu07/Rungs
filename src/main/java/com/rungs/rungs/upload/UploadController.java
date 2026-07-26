package com.rungs.rungs.upload;

import com.rungs.rungs.upload.UploadDtos.CompleteUploadResponse;
import com.rungs.rungs.upload.UploadDtos.CreateUploadRequest;
import com.rungs.rungs.upload.UploadDtos.CreateUploadResponse;
import com.rungs.rungs.upload.UploadDtos.UploadView;
import com.rungs.rungs.upload.UploadService.CompletionOutcome;
import com.rungs.rungs.web.CallerIdentity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/uploads")
public class UploadController {

	private final UploadService uploadService;
	private final CallerIdentity caller;

	public UploadController(UploadService uploadService, CallerIdentity caller) {
		this.uploadService = uploadService;
		this.caller = caller;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CreateUploadResponse create(@Valid @RequestBody CreateUploadRequest body, HttpServletRequest request) {
		return uploadService.create(body, caller.tenantId(request), caller.userId(request));
	}

	@PostMapping("/{uploadId}/complete")
	public ResponseEntity<CompleteUploadResponse> complete(@PathVariable UUID uploadId, HttpServletRequest request) {
		CompletionOutcome outcome = uploadService.complete(uploadId, caller.tenantId(request));
		// 202 the first time the pipeline is started, 200 for an idempotent replay.
		return ResponseEntity.status(outcome.newlyCreated() ? HttpStatus.ACCEPTED : HttpStatus.OK)
				.body(outcome.response());
	}

	@GetMapping("/{uploadId}")
	public UploadView get(@PathVariable UUID uploadId, HttpServletRequest request) {
		return uploadService.view(uploadId, caller.tenantId(request));
	}
}
