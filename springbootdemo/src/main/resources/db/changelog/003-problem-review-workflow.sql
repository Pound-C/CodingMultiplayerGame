--liquibase formatted sql

--changeset leetduel:003-problem-review-workflow
ALTER TABLE users ADD COLUMN role VARCHAR(16) NOT NULL DEFAULT 'USER';

ALTER TABLE problems ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'APPROVED';
ALTER TABLE problems ADD COLUMN submitted_by_user_id BIGINT REFERENCES users (id);
ALTER TABLE problems ADD COLUMN reviewed_by_user_id BIGINT REFERENCES users (id);
ALTER TABLE problems ADD COLUMN reviewed_at TIMESTAMPTZ;
ALTER TABLE problems ADD COLUMN review_note TEXT;

CREATE INDEX idx_problems_status ON problems (status);
