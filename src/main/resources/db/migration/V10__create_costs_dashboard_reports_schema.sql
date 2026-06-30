CREATE TABLE project_expenses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id),
    category VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    amount NUMERIC(14, 2) NOT NULL,
    expense_date DATE NOT NULL,
    created_by UUID REFERENCES users(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_project_expenses_amount_positive CHECK (amount > 0)
);

CREATE INDEX idx_project_expenses_project_id ON project_expenses(project_id);
CREATE INDEX idx_project_expenses_category ON project_expenses(category);
CREATE INDEX idx_project_expenses_expense_date ON project_expenses(expense_date);
CREATE INDEX idx_project_expenses_created_by ON project_expenses(created_by);
CREATE INDEX idx_project_expenses_active ON project_expenses(active);
