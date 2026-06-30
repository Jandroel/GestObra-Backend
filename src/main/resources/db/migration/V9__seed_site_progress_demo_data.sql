INSERT INTO permissions (code, module, action, description) VALUES
('PROGRESS_READ', 'Progress', 'READ', 'Read progress reports'),
('PROGRESS_CREATE', 'Progress', 'CREATE', 'Create progress reports'),
('PROGRESS_UPDATE', 'Progress', 'UPDATE', 'Update progress reports'),
('EVIDENCE_READ', 'Progress Evidences', 'READ', 'Read progress evidences'),
('EVIDENCE_CREATE', 'Progress Evidences', 'CREATE', 'Upload progress evidences'),
('EVIDENCE_UPDATE', 'Progress Evidences', 'UPDATE', 'Manage progress evidences'),
('TASK_READ', 'Tasks', 'READ', 'Read tasks'),
('TASK_CREATE', 'Tasks', 'CREATE', 'Create tasks'),
('TASK_UPDATE', 'Tasks', 'UPDATE', 'Update tasks'),
('DAILY_LOG_READ', 'Daily Logs', 'READ', 'Read daily logs'),
('DAILY_LOG_CREATE', 'Daily Logs', 'CREATE', 'Create daily logs'),
('DAILY_LOG_UPDATE', 'Daily Logs', 'UPDATE', 'Update daily logs')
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
    'PROGRESS_READ', 'PROGRESS_UPDATE',
    'EVIDENCE_READ', 'EVIDENCE_UPDATE',
    'TASK_READ', 'TASK_CREATE', 'TASK_UPDATE',
    'DAILY_LOG_READ'
)
WHERE r.name = 'MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PROGRESS_READ', 'PROGRESS_CREATE', 'PROGRESS_UPDATE',
    'EVIDENCE_READ', 'EVIDENCE_CREATE', 'EVIDENCE_UPDATE',
    'TASK_READ', 'TASK_CREATE', 'TASK_UPDATE',
    'DAILY_LOG_READ', 'DAILY_LOG_CREATE', 'DAILY_LOG_UPDATE'
)
WHERE r.name = 'SUPERVISOR'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('TASK_READ', 'DAILY_LOG_READ')
WHERE r.name = 'WAREHOUSE_MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO progress_reports (project_id, report_date, percentage, description, observations, status, created_by)
SELECT p.id, DATE '2026-05-08', 15, 'Demolicion y limpieza inicial completadas.', 'Se libero el area de trabajo y se retiraron residuos.', 'APPROVED', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO progress_reports (project_id, report_date, percentage, description, observations, status, created_by)
SELECT p.id, DATE '2026-05-28', 38, 'Levantamiento de muros y canalizaciones en progreso.', 'El equipo completo trabajo en muros interiores.', 'APPROVED', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO progress_reports (project_id, report_date, percentage, description, observations, status, created_by)
SELECT p.id, DATE '2026-06-18', 62, 'Instalaciones electricas y sanitarias en progreso.', 'Pendiente validacion final del tablero electrico.', 'SUBMITTED', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO progress_reports (project_id, report_date, percentage, description, observations, status, created_by)
SELECT p.id, DATE '2026-06-01', 38, 'Canalizaciones principales y estructura comercial avanzada.', 'Obra pausada por coordinacion municipal.', 'SUBMITTED', NULL
FROM projects p WHERE p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO progress_reports (project_id, report_date, percentage, description, observations, status, created_by)
SELECT p.id, DATE '2026-04-25', 100, 'Entrega final y conformidad de fachada.', 'Cliente dio conformidad a los acabados.', 'APPROVED', NULL
FROM projects p WHERE p.code = 'PRJ-2026-004'
ON CONFLICT DO NOTHING;

INSERT INTO progress_evidences (id, progress_report_id, project_id, file_name, original_file_name, file_url, file_path, content_type, size_bytes, caption, uploaded_by)
SELECT '11111111-1111-4111-8111-111111111111'::uuid, pr.id, pr.project_id, 'demo-demolicion.jpg', 'foto-avance-demolicion.jpg', '/api/v1/files/evidences/11111111-1111-4111-8111-111111111111', 'demo-demolicion.jpg', 'image/jpeg', 145000, 'Foto de avance de demolicion', NULL
FROM progress_reports pr
JOIN projects p ON p.id = pr.project_id
WHERE p.code = 'PRJ-2026-001' AND pr.percentage = 15
ON CONFLICT DO NOTHING;

INSERT INTO progress_evidences (id, progress_report_id, project_id, file_name, original_file_name, file_url, file_path, content_type, size_bytes, caption, uploaded_by)
SELECT '22222222-2222-4222-8222-222222222222'::uuid, pr.id, pr.project_id, 'demo-instalacion-electrica.jpg', 'foto-instalacion-electrica.jpg', '/api/v1/files/evidences/22222222-2222-4222-8222-222222222222', 'demo-instalacion-electrica.jpg', 'image/jpeg', 188000, 'Foto de instalacion electrica', NULL
FROM progress_reports pr
JOIN projects p ON p.id = pr.project_id
WHERE p.code = 'PRJ-2026-001' AND pr.percentage = 62
ON CONFLICT DO NOTHING;

INSERT INTO progress_evidences (id, progress_report_id, project_id, file_name, original_file_name, file_url, file_path, content_type, size_bytes, caption, uploaded_by)
SELECT '33333333-3333-4333-8333-333333333333'::uuid, pr.id, pr.project_id, 'demo-acta-conformidad.pdf', 'acta-conformidad-final.pdf', '/api/v1/files/evidences/33333333-3333-4333-8333-333333333333', 'demo-acta-conformidad.pdf', 'application/pdf', 90000, 'Acta de conformidad final', NULL
FROM progress_reports pr
JOIN projects p ON p.id = pr.project_id
WHERE p.code = 'PRJ-2026-004' AND pr.percentage = 100
ON CONFLICT DO NOTHING;

INSERT INTO tasks (project_id, title, description, priority, status, due_date, is_critical, created_by)
SELECT p.id, 'Revisar nivelacion de piso', 'Validar nivelacion antes de acabados.', 'HIGH', 'IN_PROGRESS', DATE '2026-06-28', false, NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO tasks (project_id, title, description, priority, status, due_date, is_critical, created_by)
SELECT p.id, 'Instalar tablero electrico', 'Instalacion y prueba de tablero principal.', 'CRITICAL', 'BLOCKED', DATE '2026-06-24', true, NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO tasks (project_id, title, description, priority, status, due_date, is_critical, created_by)
SELECT p.id, 'Comprar pintura adicional', 'Coordinar compra de pintura para retoques.', 'MEDIUM', 'TODO', DATE '2026-07-02', false, NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO tasks (project_id, title, description, priority, status, due_date, is_critical, created_by)
SELECT p.id, 'Coordinar inspeccion municipal', 'Solicitar reprogramacion de inspeccion.', 'HIGH', 'TODO', DATE '2026-06-30', false, NULL
FROM projects p WHERE p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO tasks (project_id, title, description, priority, status, due_date, is_critical, created_by)
SELECT p.id, 'Cerrar observaciones de cliente', 'Atender observaciones antes de cierre documental.', 'CRITICAL', 'DONE', DATE '2026-04-27', true, NULL
FROM projects p WHERE p.code = 'PRJ-2026-004'
ON CONFLICT DO NOTHING;

UPDATE tasks
SET completed_at = TIMESTAMP '2026-04-27 16:30:00'
WHERE title = 'Cerrar observaciones de cliente' AND status = 'DONE';

INSERT INTO daily_logs (project_id, log_date, weather, summary, worker_count, activities, issues, materials_used, observations, created_by)
SELECT p.id, DATE '2026-06-14', 'SUNNY', 'Dia con actividades de tarrajeo y avance interior.', 6, 'Tarrajeo de muros interiores y limpieza de area.', NULL, 'Cemento y arena gruesa', 'Equipo completo en obra.', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO daily_logs (project_id, log_date, weather, summary, worker_count, activities, issues, materials_used, observations, created_by)
SELECT p.id, DATE '2026-06-17', 'RAINY', 'Dia con retraso por lluvia y actividades interiores.', 4, 'Se priorizaron canalizaciones internas.', 'Ingreso de humedad en zona de almacen temporal.', 'Cable THW y tubo PVC', 'Revisar proteccion de materiales.', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO daily_logs (project_id, log_date, weather, summary, worker_count, activities, issues, materials_used, observations, created_by)
SELECT p.id, DATE '2026-06-18', 'CLOUDY', 'Dia con recepcion de materiales y salida de inventario hacia obra.', 5, 'Recepcion, conteo y traslado de materiales.', NULL, 'Cemento, ladrillos y cable', 'Inventario actualizado por almacen.', NULL
FROM projects p WHERE p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO daily_logs (project_id, log_date, weather, summary, worker_count, activities, issues, materials_used, observations, created_by)
SELECT p.id, DATE '2026-06-20', 'WINDY', 'Inspeccion de instalaciones electricas.', 3, 'Revision de canalizaciones y tablero pendiente.', 'Inspeccion municipal reprogramada.', 'Cable THW', 'Mantener seguimiento a observaciones.', NULL
FROM projects p WHERE p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;
