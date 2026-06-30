INSERT INTO permissions (code, module, action, description) VALUES
('COST_READ', 'Costs', 'READ', 'Read project costs'),
('COST_CREATE', 'Costs', 'CREATE', 'Create project expenses'),
('COST_UPDATE', 'Costs', 'UPDATE', 'Update project expenses'),
('DASHBOARD_READ', 'Dashboard', 'READ', 'Read dashboard metrics'),
('REPORT_EXPORT', 'Reports', 'EXPORT', 'Export reports')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN (
    'COST_READ', 'COST_CREATE', 'COST_UPDATE',
    'DASHBOARD_READ', 'REPORT_READ', 'REPORT_EXPORT'
)
WHERE r.name = 'MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('DASHBOARD_READ', 'REPORT_READ')
WHERE r.name = 'SUPERVISOR'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('DASHBOARD_READ', 'REPORT_READ')
WHERE r.name = 'WAREHOUSE_MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'TRANSPORT', 'Transporte de materiales hacia obra', 420.00, DATE '2026-06-08', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'EQUIPMENT', 'Alquiler de mezcladora por jornada', 680.00, DATE '2026-06-12', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'PERMIT', 'Pago de permiso municipal complementario', 950.00, DATE '2026-06-15', NULL
FROM projects p WHERE p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'SERVICE', 'Servicio de eliminacion de desmonte', 540.00, DATE '2026-06-18', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'OTHER', 'Reparacion menor de herramienta', 180.00, DATE '2026-06-19', NULL
FROM projects p WHERE p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'LABOR', 'Movilidad de cuadrilla para cierre de observaciones', 260.00, DATE '2026-04-24', NULL
FROM projects p WHERE p.code = 'PRJ-2026-004'
ON CONFLICT DO NOTHING;

INSERT INTO project_expenses (project_id, category, description, amount, expense_date, created_by)
SELECT p.id, 'SERVICE', 'Servicio de limpieza final', 390.00, DATE '2026-04-26', NULL
FROM projects p WHERE p.code = 'PRJ-2026-004'
ON CONFLICT DO NOTHING;
