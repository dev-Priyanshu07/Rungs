-- The hot path. Partial index keeps it small as the table grows.
CREATE INDEX idx_tasks_claimable
    ON tasks (type, priority DESC, created_at)
    WHERE status = 'QUEUED';

-- Used by the lease reaper.
CREATE INDEX idx_tasks_leased
    ON tasks (lease_expires_at)
    WHERE status = 'RUNNING';

-- Used for job fan-in checks and status queries.
CREATE INDEX idx_tasks_job ON tasks (job_id, status);
