CREATE TABLE progress_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id),
    report_date DATE NOT NULL,
    percentage INTEGER NOT NULL,
    description VARCHAR(1200) NOT NULL,
    observations VARCHAR(1200),
    status VARCHAR(30) NOT NULL,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_progress_reports_percentage_range CHECK (percentage BETWEEN 0 AND 100)
);

CREATE TABLE progress_evidences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    progress_report_id UUID NOT NULL REFERENCES progress_reports(id),
    project_id UUID NOT NULL REFERENCES projects(id),
    file_name VARCHAR(180) NOT NULL,
    original_file_name VARCHAR(240) NOT NULL,
    file_url VARCHAR(300) NOT NULL,
    file_path VARCHAR(600) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    caption VARCHAR(300),
    uploaded_by UUID REFERENCES users(id),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_progress_evidences_size_non_negative CHECK (size_bytes >= 0)
);

CREATE TABLE tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id),
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1000),
    assigned_to_user_id UUID REFERENCES users(id),
    priority VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    due_date DATE,
    is_critical BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE TABLE daily_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id),
    log_date DATE NOT NULL,
    weather VARCHAR(30) NOT NULL,
    summary VARCHAR(1000),
    worker_count INTEGER NOT NULL DEFAULT 0,
    activities VARCHAR(2000),
    issues VARCHAR(1600),
    materials_used VARCHAR(1200),
    observations VARCHAR(1200),
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_daily_logs_worker_count_non_negative CHECK (worker_count >= 0),
    CONSTRAINT ck_daily_logs_content CHECK (
        summary IS NOT NULL OR activities IS NOT NULL
    )
);

CREATE INDEX idx_progress_reports_project_id ON progress_reports(project_id);
CREATE INDEX idx_progress_reports_report_date ON progress_reports(report_date);
CREATE INDEX idx_progress_reports_status ON progress_reports(status);
CREATE INDEX idx_progress_evidences_progress_report_id ON progress_evidences(progress_report_id);
CREATE INDEX idx_progress_evidences_project_id ON progress_evidences(project_id);
CREATE INDEX idx_progress_evidences_content_type ON progress_evidences(content_type);
CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_tasks_assigned_to_user_id ON tasks(assigned_to_user_id);
CREATE INDEX idx_daily_logs_project_id ON daily_logs(project_id);
CREATE INDEX idx_daily_logs_log_date ON daily_logs(log_date);
CREATE INDEX idx_daily_logs_weather ON daily_logs(weather);

CREATE UNIQUE INDEX uq_daily_logs_project_date ON daily_logs(project_id, log_date);
