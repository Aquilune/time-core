CREATE TABLE IF NOT EXISTS schedule (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    location VARCHAR(120),
    category VARCHAR(30) NOT NULL DEFAULT 'STUDY',
    priority VARCHAR(30) NOT NULL DEFAULT 'MEDIUM',
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_schedule_start_time ON schedule (start_time);
CREATE INDEX IF NOT EXISTS idx_schedule_category ON schedule (category);
CREATE INDEX IF NOT EXISTS idx_schedule_priority ON schedule (priority);
CREATE INDEX IF NOT EXISTS idx_schedule_completed ON schedule (completed);

CREATE TABLE IF NOT EXISTS daily_task (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS daily_task_completion (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES daily_task(id) ON DELETE CASCADE,
    task_date DATE NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_daily_task_completion_task_date UNIQUE (task_id, task_date)
);

CREATE TABLE IF NOT EXISTS reminder_message (
    id BIGSERIAL PRIMARY KEY,
    daily_task_id BIGINT NOT NULL REFERENCES daily_task(id) ON DELETE CASCADE,
    reminder_date DATE NOT NULL,
    title VARCHAR(160) NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_reminder_message_task_date UNIQUE (daily_task_id, reminder_date)
);

CREATE INDEX IF NOT EXISTS idx_daily_task_enabled ON daily_task (enabled);
CREATE INDEX IF NOT EXISTS idx_daily_task_completion_date ON daily_task_completion (task_date);
CREATE INDEX IF NOT EXISTS idx_reminder_message_read ON reminder_message (is_read);
CREATE INDEX IF NOT EXISTS idx_reminder_message_created_at ON reminder_message (created_at);

CREATE TABLE IF NOT EXISTS personal_profile (
    id BIGSERIAL PRIMARY KEY,
    display_name VARCHAR(80) NOT NULL,
    headline VARCHAR(120),
    location VARCHAR(120),
    role VARCHAR(120),
    education VARCHAR(120),
    bio TEXT,
    vision TEXT,
    current_focus TEXT,
    long_term_goal TEXT,
    confidence_note TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS profile_item (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT,
    tag VARCHAR(120),
    sort_order INTEGER NOT NULL DEFAULT 0,
    visible BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_profile_item_type_sort ON profile_item (type, sort_order);
CREATE INDEX IF NOT EXISTS idx_profile_item_visible ON profile_item (visible);
