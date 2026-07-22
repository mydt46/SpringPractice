--liquibase formatted sql

--changeset mydt:03-create-curr-task-table
CREATE TABLE curr_task (
    task_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    user_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    counted_times INT NOT NULL DEFAULT 0,
    expected_times INT,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    PRIMARY KEY (task_id)
);

--changeset mydt:03-create-curr-times-table
CREATE TABLE curr_times (
    times_id BIGINT NOT NULL AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    expected_day INT,
    status VARCHAR(30) NOT NULL,
    action_type VARCHAR(30),
    created_at DATETIME(6),
    updated_at DATETIME(6),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    PRIMARY KEY (times_id),
    CONSTRAINT fk_curr_times_curr_task FOREIGN KEY (task_id) REFERENCES curr_task (task_id) ON DELETE CASCADE
);

--changeset mydt:03-create-daily-task-table
CREATE TABLE daily_task (
    daily_task_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    times_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    task_date DATE NOT NULL,
    completed_date DATETIME(6),
    time_custom VARCHAR(255),
    created_at DATETIME(6),
    updated_at DATETIME(6),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    PRIMARY KEY (daily_task_id)
);

--changeset mydt:03-add-cleaning-schedule-indexes
CREATE INDEX idx_curr_task_user_status ON curr_task (user_id, status);
CREATE INDEX idx_curr_times_task ON curr_times (task_id);
CREATE INDEX idx_daily_task_user_date ON daily_task (user_id, task_date);
ALTER TABLE daily_task
    ADD CONSTRAINT uk_daily_task_generation UNIQUE (user_id, task_id, times_id, task_date);
