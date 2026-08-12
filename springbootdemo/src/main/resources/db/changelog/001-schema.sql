--liquibase formatted sql

--changeset leetduel:001-schema
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(32)  NOT NULL UNIQUE,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rating        INT          NOT NULL DEFAULT 1200,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE problems (
    id                 BIGSERIAL PRIMARY KEY,
    slug               VARCHAR(64)  NOT NULL UNIQUE,
    title              VARCHAR(128) NOT NULL,
    statement_markdown TEXT         NOT NULL,
    difficulty         VARCHAR(16)  NOT NULL,
    function_name      VARCHAR(64)  NOT NULL,
    params_json        TEXT         NOT NULL,
    return_type        VARCHAR(16)  NOT NULL,
    java_stub          TEXT         NOT NULL,
    python_stub        TEXT         NOT NULL,
    js_stub            TEXT         NOT NULL,
    time_limit_ms      INT          NOT NULL DEFAULT 2000,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE test_cases (
    id              BIGSERIAL PRIMARY KEY,
    problem_id      BIGINT NOT NULL REFERENCES problems (id) ON DELETE CASCADE,
    input           TEXT    NOT NULL,
    expected_output TEXT    NOT NULL,
    is_sample       BOOLEAN NOT NULL DEFAULT FALSE,
    order_index     INT     NOT NULL DEFAULT 0
);
CREATE INDEX idx_test_cases_problem_id ON test_cases (problem_id);

CREATE TABLE matches (
    id               BIGSERIAL PRIMARY KEY,
    mode             VARCHAR(16) NOT NULL,
    status           VARCHAR(16) NOT NULL DEFAULT 'WAITING',
    problem_id       BIGINT REFERENCES problems (id),
    room_code        VARCHAR(8) UNIQUE,
    host_user_id     BIGINT,
    duration_seconds INT         NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at       TIMESTAMPTZ,
    ended_at         TIMESTAMPTZ
);

CREATE TABLE match_participants (
    id             BIGSERIAL PRIMARY KEY,
    match_id       BIGINT      NOT NULL REFERENCES matches (id) ON DELETE CASCADE,
    user_id        BIGINT      NOT NULL REFERENCES users (id),
    rating_before  INT         NOT NULL,
    rating_after   INT,
    status         VARCHAR(16) NOT NULL DEFAULT 'JOINED',
    finish_time_ms BIGINT,
    rank_position  INT,
    joined_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (match_id, user_id)
);
CREATE INDEX idx_match_participants_match_id ON match_participants (match_id);
CREATE INDEX idx_match_participants_user_id ON match_participants (user_id);

CREATE TABLE submissions (
    id             BIGSERIAL PRIMARY KEY,
    match_id       BIGINT REFERENCES matches (id),
    participant_id BIGINT REFERENCES match_participants (id),
    user_id        BIGINT      NOT NULL REFERENCES users (id),
    problem_id     BIGINT      NOT NULL REFERENCES problems (id),
    language       VARCHAR(16) NOT NULL,
    source_code    TEXT        NOT NULL,
    status         VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    total_tests    INT,
    passed_tests   INT,
    runtime_ms     BIGINT,
    fail_message   TEXT,
    submitted_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    judged_at      TIMESTAMPTZ
);
CREATE INDEX idx_submissions_user_id ON submissions (user_id);
CREATE INDEX idx_submissions_match_id ON submissions (match_id);
