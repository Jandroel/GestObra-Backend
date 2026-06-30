CREATE TABLE clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(160) NOT NULL,
    document_number VARCHAR(40) UNIQUE,
    email VARCHAR(150),
    phone VARCHAR(40),
    address VARCHAR(240),
    contact_name VARCHAR(120),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(800),
    location VARCHAR(240),
    client_id UUID NOT NULL REFERENCES clients(id),
    responsible_user_id UUID REFERENCES users(id),
    start_date DATE NOT NULL,
    end_date DATE,
    estimated_budget NUMERIC(14, 2) NOT NULL DEFAULT 0,
    actual_cost NUMERIC(14, 2) NOT NULL DEFAULT 0,
    progress_percentage INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_projects_budget_non_negative CHECK (estimated_budget >= 0),
    CONSTRAINT ck_projects_actual_cost_non_negative CHECK (actual_cost >= 0),
    CONSTRAINT ck_projects_progress_range CHECK (progress_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_projects_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE workers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    document_number VARCHAR(40) NOT NULL UNIQUE,
    phone VARCHAR(40),
    email VARCHAR(150),
    trade VARCHAR(40) NOT NULL,
    daily_rate NUMERIC(12, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_workers_daily_rate_non_negative CHECK (daily_rate >= 0)
);

CREATE TABLE project_workers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id),
    worker_id UUID NOT NULL REFERENCES workers(id),
    role_on_project VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    agreed_daily_rate NUMERIC(12, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_project_workers_rate_non_negative CHECK (agreed_daily_rate >= 0),
    CONSTRAINT ck_project_workers_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE INDEX idx_clients_status ON clients(status);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_priority ON projects(priority);
CREATE INDEX idx_projects_client_id ON projects(client_id);
CREATE INDEX idx_projects_responsible_user_id ON projects(responsible_user_id);
CREATE INDEX idx_workers_status ON workers(status);
CREATE INDEX idx_workers_trade ON workers(trade);
CREATE INDEX idx_project_workers_project_id ON project_workers(project_id);
CREATE INDEX idx_project_workers_worker_id ON project_workers(worker_id);
CREATE INDEX idx_project_workers_status ON project_workers(status);

CREATE UNIQUE INDEX uq_project_workers_active_assignment
    ON project_workers(project_id, worker_id)
    WHERE status = 'ACTIVE';
