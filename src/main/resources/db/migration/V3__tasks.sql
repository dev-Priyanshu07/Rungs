CREATE TABLE tasks (
    id                UUID PRIMARY KEY,
    job_id            UUID        NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    tenant_id         UUID        NOT NULL,
    type              TEXT        NOT NULL,
    status            TEXT        NOT NULL,
    priority          INT         NOT NULL DEFAULT 0,
    required          BOOLEAN     NOT NULL DEFAULT TRUE,

    params            JSONB       NOT NULL DEFAULT '{}'::jsonb,
    output            JSONB,

    pending_deps      INT         NOT NULL DEFAULT 0,

    attempt_count     INT         NOT NULL DEFAULT 0,
    max_attempts      INT         NOT NULL DEFAULT 3,

    worker_id         TEXT,
    lease_expires_at  TIMESTAMPTZ,
    last_heartbeat_at TIMESTAMPTZ,
    progress_pct      INT         NOT NULL DEFAULT 0,

    error_code        TEXT,
    error_message     TEXT,
    failure_kind      TEXT,
    trace_id          TEXT,

    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at        TIMESTAMPTZ,
    finished_at       TIMESTAMPTZ,

    CONSTRAINT tasks_status_check
        CHECK (status IN ('BLOCKED','QUEUED','RUNNING','SUCCEEDED','FAILED','DEAD')),
    CONSTRAINT tasks_type_check
        CHECK (type IN ('PROBE','TRANSCODE','THUMBNAIL','PREVIEW_GIF','PACKAGE'))
);

CREATE TABLE task_dependencies (
    parent_task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    child_task_id  UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    PRIMARY KEY (parent_task_id, child_task_id)
);

CREATE INDEX idx_task_deps_parent ON task_dependencies (parent_task_id);
