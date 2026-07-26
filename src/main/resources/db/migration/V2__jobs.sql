CREATE TABLE jobs (
    id                 UUID PRIMARY KEY,
    upload_id          UUID        NOT NULL UNIQUE REFERENCES uploads(id),
    tenant_id          UUID        NOT NULL,
    status             TEXT        NOT NULL,
    profile            TEXT        NOT NULL,

    source_bucket      TEXT        NOT NULL,
    source_key         TEXT        NOT NULL,
    source_version_id  TEXT,
    source_size_bytes  BIGINT      NOT NULL,

    -- populated by PROBE
    duration_seconds   NUMERIC(10,3),
    width              INT,
    height             INT,
    frame_rate         NUMERIC(8,3),
    video_codec        TEXT,
    audio_codec        TEXT,
    has_audio          BOOLEAN,
    source_bitrate_bps BIGINT,

    -- populated on completion
    playback_url       TEXT,
    poster_url         TEXT,
    preview_gif_url    TEXT,

    error_code         TEXT,
    error_message      TEXT,
    trace_id           TEXT,

    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at       TIMESTAMPTZ,
    CONSTRAINT jobs_status_check
        CHECK (status IN ('PROBING','PLANNED','RUNNING','COMPLETED','FAILED'))
);

CREATE INDEX idx_jobs_tenant ON jobs (tenant_id, created_at DESC);
CREATE INDEX idx_jobs_status ON jobs (status) WHERE status IN ('PROBING','RUNNING');
