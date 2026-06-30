INSERT INTO permissions (code, module, action, description) VALUES
('CLIENT_READ', 'Clients', 'READ', 'Read clients'),
('CLIENT_CREATE', 'Clients', 'CREATE', 'Create clients'),
('CLIENT_UPDATE', 'Clients', 'UPDATE', 'Update clients'),
('PROJECT_UPDATE', 'Projects', 'UPDATE', 'Update projects'),
('WORKER_READ', 'Workers', 'READ', 'Read workers'),
('WORKER_CREATE', 'Workers', 'CREATE', 'Create workers'),
('WORKER_UPDATE', 'Workers', 'UPDATE', 'Update workers'),
('PROJECT_WORKER_READ', 'Project Workers', 'READ', 'Read project worker assignments'),
('PROJECT_WORKER_CREATE', 'Project Workers', 'CREATE', 'Create project worker assignments'),
('PROJECT_WORKER_UPDATE', 'Project Workers', 'UPDATE', 'Update project worker assignments')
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
    'CLIENT_READ', 'CLIENT_CREATE', 'CLIENT_UPDATE',
    'PROJECT_READ', 'PROJECT_CREATE', 'PROJECT_UPDATE',
    'WORKER_READ', 'WORKER_CREATE', 'WORKER_UPDATE',
    'PROJECT_WORKER_READ', 'PROJECT_WORKER_CREATE', 'PROJECT_WORKER_UPDATE'
)
WHERE r.name = 'MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('CLIENT_READ', 'PROJECT_READ', 'WORKER_READ', 'PROJECT_WORKER_READ')
WHERE r.name = 'SUPERVISOR'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('PROJECT_READ')
WHERE r.name = 'WAREHOUSE_MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO clients (name, document_number, email, phone, address, contact_name, status) VALUES
('Constructora San Miguel S.A.C.', '20123456781', 'contacto@sanmiguel.demo', '+51 900 111 222', 'Av. Industrial 120, Lima', 'Raul Benavides', 'ACTIVE'),
('Inversiones Alameda Norte', '20456789012', 'operaciones@alamedanorte.demo', '+51 900 222 333', 'Jr. Alameda 450, Lima', 'Lucia Paredes', 'ACTIVE'),
('Familia Rojas Quintana', 'DNI-45871236', 'familia.rojas@gestobra.demo', '+51 900 333 444', 'Calle Los Fresnos 118, Lima', 'Mario Rojas', 'ACTIVE'),
('Comercial Los Cedros E.I.R.L.', '20678912345', 'administracion@loscedros.demo', '+51 900 444 555', 'Av. Los Cedros 900, Lima', 'Elena Prieto', 'ACTIVE')
ON CONFLICT (document_number) DO NOTHING;

INSERT INTO projects (code, name, description, location, client_id, start_date, end_date, estimated_budget, actual_cost, progress_percentage, status, priority)
SELECT 'PRJ-2026-001', 'Remodelacion Oficina Central', 'Interior remodeling, electrical updates and office finishes.', 'Miraflores, Lima', c.id, DATE '2026-05-04', DATE '2026-08-30', 85000.00, 0.00, 62, 'IN_PROGRESS', 'HIGH'
FROM clients c WHERE c.document_number = '20678912345'
ON CONFLICT (code) DO NOTHING;

INSERT INTO projects (code, name, description, location, client_id, start_date, end_date, estimated_budget, actual_cost, progress_percentage, status, priority)
SELECT 'PRJ-2026-002', 'Vivienda Familiar Rojas', 'New residential construction for a family house.', 'Santiago de Surco, Lima', c.id, DATE '2026-07-01', DATE '2027-01-15', 145000.00, 0.00, 8, 'PLANNED', 'MEDIUM'
FROM clients c WHERE c.document_number = 'DNI-45871236'
ON CONFLICT (code) DO NOTHING;

INSERT INTO projects (code, name, description, location, client_id, start_date, end_date, estimated_budget, actual_cost, progress_percentage, status, priority)
SELECT 'PRJ-2026-003', 'Local Comercial Alameda', 'Commercial space construction and adaptation.', 'Los Olivos, Lima', c.id, DATE '2026-04-10', DATE '2026-10-20', 210000.00, 0.00, 38, 'PAUSED', 'CRITICAL'
FROM clients c WHERE c.document_number = '20456789012'
ON CONFLICT (code) DO NOTHING;

INSERT INTO projects (code, name, description, location, client_id, start_date, end_date, estimated_budget, actual_cost, progress_percentage, status, priority)
SELECT 'PRJ-2026-004', 'Mantenimiento Fachada San Miguel', 'Facade maintenance, painting and minor structural repairs.', 'San Miguel, Lima', c.id, DATE '2026-02-01', DATE '2026-04-30', 42000.00, 0.00, 100, 'COMPLETED', 'LOW'
FROM clients c WHERE c.document_number = '20123456781'
ON CONFLICT (code) DO NOTHING;

INSERT INTO workers (first_name, last_name, document_number, phone, email, trade, daily_rate, status) VALUES
('Pedro', 'Castillo', 'W-1001', '+51 901 111 111', 'pedro.castillo@worker.demo', 'MASTER_BUILDER', 180.00, 'AVAILABLE'),
('Rosa', 'Salazar', 'W-1002', '+51 901 222 222', 'rosa.salazar@worker.demo', 'ELECTRICIAN', 160.00, 'AVAILABLE'),
('Javier', 'Pineda', 'W-1003', '+51 901 333 333', 'javier.pineda@worker.demo', 'PLUMBER', 150.00, 'AVAILABLE'),
('Marcos', 'Leon', 'W-1004', '+51 901 444 444', 'marcos.leon@worker.demo', 'MASON', 130.00, 'AVAILABLE'),
('Daniela', 'Campos', 'W-1005', '+51 901 555 555', 'daniela.campos@worker.demo', 'PAINTER', 120.00, 'AVAILABLE'),
('Hector', 'Ramos', 'W-1006', '+51 901 666 666', 'hector.ramos@worker.demo', 'HELPER', 90.00, 'AVAILABLE')
ON CONFLICT (document_number) DO NOTHING;

INSERT INTO project_workers (project_id, worker_id, role_on_project, start_date, end_date, agreed_daily_rate, status)
SELECT p.id, w.id, 'Site lead', DATE '2026-05-04', NULL, 180.00, 'ACTIVE'
FROM projects p, workers w
WHERE p.code = 'PRJ-2026-001' AND w.document_number = 'W-1001'
ON CONFLICT DO NOTHING;

INSERT INTO project_workers (project_id, worker_id, role_on_project, start_date, end_date, agreed_daily_rate, status)
SELECT p.id, w.id, 'Electrical installation', DATE '2026-06-10', NULL, 160.00, 'ACTIVE'
FROM projects p, workers w
WHERE p.code = 'PRJ-2026-001' AND w.document_number = 'W-1002'
ON CONFLICT DO NOTHING;

INSERT INTO project_workers (project_id, worker_id, role_on_project, start_date, end_date, agreed_daily_rate, status)
SELECT p.id, w.id, 'Masonry works', DATE '2026-04-15', NULL, 130.00, 'ACTIVE'
FROM projects p, workers w
WHERE p.code = 'PRJ-2026-003' AND w.document_number = 'W-1004'
ON CONFLICT DO NOTHING;

UPDATE workers
SET status = 'ASSIGNED'
WHERE document_number IN ('W-1001', 'W-1002', 'W-1004');
