CREATE TABLE uploads (
    id                    UUID PRIMARY KEY,
    tenant_id             UUID        NOT NULL,
    user_id               UUID        NOT NULL,
    filename              TEXT        NOT NULL,
    declared_content_type TEXT        NOT NULL,
    declared_size_bytes   BIGINT      NOT NULL,
    requested_profile     TEXT        NOT NULL,
    storage_bucket        TEXT        NOT NULL,
    storage_key           TEXT        NOT NULL,
    status                TEXT        NOT NULL,
    actual_size_bytes     BIGINT,
    etag                  TEXT,
    version_id            TEXT,
    presign_expires_at    TIMESTAMPTZ NOT NULL,
    trace_id              TEXT,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uploads_status_check
        CHECK (status IN ('PENDING','UPLOADED','ABANDONED','REJECTED'))
);

CREATE INDEX idx_uploads_tenant ON uploads (tenant_id, created_at DESC);
CREATE INDEX idx_uploads_pending_expiry
    ON uploads (presign_expires_at) WHERE status = 'PENDING';
