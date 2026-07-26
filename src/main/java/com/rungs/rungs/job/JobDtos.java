package com.rungs.rungs.job;

import com.rungs.rungs.task.TaskStatus;
import com.rungs.rungs.task.TaskType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class JobDtos {

	private JobDtos() {
	}

	public record JobView(
			UUID jobId,
			JobStatus status,
			int progressPct,
			String profile,
			String sourceKey,
			long sourceSizeBytes,
			List<TaskView> tasks,
			Instant createdAt) {
	}

	public record TaskView(TaskType type, TaskStatus status, int progressPct) {
	}
}
