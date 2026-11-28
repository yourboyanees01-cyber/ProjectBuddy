-- ProjectBuddy database initialization.
-- Execute statements in order on a fresh JDBC connection in autocommit mode.
-- Enable foreign keys on every JDBC connection, before starting a transaction.
PRAGMA foreign_keys = ON;

BEGIN;

CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY,
    display_name  TEXT NOT NULL CHECK (length(trim(display_name)) > 0),
    sign_in_id    TEXT NOT NULL UNIQUE CHECK (length(trim(sign_in_id)) > 0),
    password_hash TEXT NOT NULL CHECK (length(trim(password_hash)) > 0),
    role          TEXT NOT NULL DEFAULT 'STUDENT'
                  CHECK (role IN ('STUDENT', 'ADMIN')),
    is_active     INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1))
);

CREATE TABLE IF NOT EXISTS teams (
    team_id        INTEGER PRIMARY KEY,
    creator_id     INTEGER NOT NULL REFERENCES users(user_id),
    course_label   TEXT NOT NULL CHECK (length(trim(course_label)) > 0),
    project_title  TEXT NOT NULL CHECK (length(trim(project_title)) > 0),
    description    TEXT NOT NULL CHECK (length(trim(description)) > 0),
    desired_skills TEXT NOT NULL CHECK (length(trim(desired_skills)) > 0),
    capacity       INTEGER NOT NULL CHECK (typeof(capacity) = 'integer' AND capacity >= 2),
    is_hidden      INTEGER NOT NULL DEFAULT 0 CHECK (is_hidden IN (0, 1))
);

CREATE TABLE IF NOT EXISTS team_members (
    team_id INTEGER NOT NULL REFERENCES teams(team_id),
    user_id INTEGER NOT NULL REFERENCES users(user_id),
    PRIMARY KEY (team_id, user_id)
);

CREATE TABLE IF NOT EXISTS join_requests (
    request_id   INTEGER PRIMARY KEY,
    team_id      INTEGER NOT NULL REFERENCES teams(team_id),
    applicant_id INTEGER NOT NULL REFERENCES users(user_id),
    status       TEXT NOT NULL DEFAULT 'PENDING'
                 CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED'))
);

-- Preserve request history while allowing a new request after a decline.
CREATE UNIQUE INDEX IF NOT EXISTS one_pending_request_per_applicant_team
    ON join_requests (team_id, applicant_id)
    WHERE status = 'PENDING';

COMMIT;

-- Application transaction rules:
-- Create the team and insert its creator's membership in one transaction.
-- Before approving, start a write transaction (BEGIN IMMEDIATE or the JDBC
-- driver's equivalent). Verify team ownership, pending status, applicant
-- eligibility and available capacity on that connection. Insert membership
-- and update the request together. Roll back if either write fails or the
-- team is full. A full team leaves the request pending.
-- Calculate open places as capacity minus the team's current member count.
