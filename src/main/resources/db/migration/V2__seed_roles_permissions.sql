INSERT INTO permissions (code, module, action, description) VALUES
('USER_READ', 'Users', 'READ', 'Read users'),
('USER_CREATE', 'Users', 'CREATE', 'Create users'),
('USER_UPDATE', 'Users', 'UPDATE', 'Update users'),
('ROLE_READ', 'Roles', 'READ', 'Read roles'),
('ROLE_MANAGE', 'Roles', 'MANAGE', 'Manage role permissions'),
('PROJECT_READ', 'Projects', 'READ', 'Read projects'),
('PROJECT_CREATE', 'Projects', 'CREATE', 'Create projects'),
('INVENTORY_READ', 'Inventory', 'READ', 'Read inventory'),
('INVENTORY_CREATE', 'Inventory', 'CREATE', 'Create inventory movements'),
('REPORT_READ', 'Reports', 'READ', 'Read reports')
ON CONFLICT (code) DO NOTHING;

INSERT INTO roles (name, description) VALUES
('ADMIN', 'Full access to GestObra administration'),
('MANAGER', 'Project, cost, dashboard and report management'),
('SUPERVISOR', 'Site progress, tasks and daily log operations'),
('WAREHOUSE_MANAGER', 'Materials and inventory operations'),
('CLIENT', 'Read-only client access prepared for future phases')
ON CONFLICT (name) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('USER_READ', 'ROLE_READ', 'PROJECT_READ', 'PROJECT_CREATE', 'REPORT_READ')
WHERE r.name = 'MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('PROJECT_READ')
WHERE r.name = 'SUPERVISOR'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('INVENTORY_READ', 'INVENTORY_CREATE')
WHERE r.name = 'WAREHOUSE_MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('PROJECT_READ', 'REPORT_READ')
WHERE r.name = 'CLIENT'
ON CONFLICT DO NOTHING;
