package com.rungs.rungs.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Only the columns needed to create a task are mapped. Lease, attempt and output columns
 * exist in the schema but belong to the dispatch milestone.
 */
@Entity
@Table(name = "tasks")
public class Task {

	@Id
	private UUID id;

	@Column(name = "job_id", nullable = false)
	private UUID jobId;

	@Column(name = "tenant_id", nullable = false)
	private UUID tenantId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TaskType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TaskStatus status;

	@Column(nullable = false)
	private int priority;

	@Column(nullable = false)
	private boolean required;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private String params;

	@Column(name = "pending_deps", nullable = false)
	private int pendingDeps;

	@Column(name = "attempt_count", nullable = false)
	private int attemptCount;

	@Column(name = "max_attempts", nullable = false)
	private int maxAttempts;

	@Column(name = "progress_pct", nullable = false)
	private int progressPct;

	@Column(name = "trace_id")
	private String traceId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Task() {
	}

	public Task(UUID id, UUID jobId, UUID tenantId, TaskType type, TaskStatus status, int priority, boolean required,
			String params, int pendingDeps, int maxAttempts, String traceId, Instant now) {
		this.id = id;
		this.jobId = jobId;
		this.tenantId = tenantId;
		this.type = type;
		this.status = status;
		this.priority = priority;
		this.required = required;
		this.params = params;
		this.pendingDeps = pendingDeps;
		this.attemptCount = 0;
		this.maxAttempts = maxAttempts;
		this.progressPct = 0;
		this.traceId = traceId;
		this.createdAt = now;
		this.updatedAt = now;
	}

	public UUID getId() {
		return id;
	}

	public TaskType getType() {
		return type;
	}

	public TaskStatus getStatus() {
		return status;
	}

	public int getProgressPct() {
		return progressPct;
	}
}
