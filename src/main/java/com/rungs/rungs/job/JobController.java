package com.rungs.rungs.job;

import com.rungs.rungs.job.JobDtos.JobView;
import com.rungs.rungs.job.JobDtos.TaskView;
import com.rungs.rungs.task.Task;
import com.rungs.rungs.task.TaskRepository;
import com.rungs.rungs.web.ApiException;
import com.rungs.rungs.web.CallerIdentity;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/jobs")
public class JobController {

	private static final Logger log = LoggerFactory.getLogger(JobController.class);

	private final JobRepository jobs;
	private final TaskRepository tasks;
	private final CallerIdentity caller;

	public JobController(JobRepository jobs, TaskRepository tasks, CallerIdentity caller) {
		this.jobs = jobs;
		this.tasks = tasks;
		this.caller = caller;
	}

	@GetMapping("/{jobId}")
	@Transactional(readOnly = true)
	public JobView get(@PathVariable UUID jobId, HttpServletRequest request) {
		UUID tenantId = caller.tenantId(request);
		Job job = jobs.findById(jobId)
				.filter(candidate -> candidate.getTenantId().equals(tenantId))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "JOB_NOT_FOUND", "Job not found."));

		List<TaskView> taskViews = tasks.findByJobIdOrderByCreatedAt(jobId).stream()
				.map(task -> new TaskView(task.getType(), task.getStatus(), task.getProgressPct()))
				.toList();

		log.debug("Job viewed: jobId={} status={} tasks={}", jobId, job.getStatus(), taskViews.size());

		// Duration-weighted progress arrives with the planner; nothing executes tasks yet.
		return new JobView(job.getId(), job.getStatus(), 0, job.getProfile(), job.getSourceKey(),
				job.getSourceSizeBytes(), taskViews, job.getCreatedAt());
	}
}
