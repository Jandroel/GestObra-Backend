INSERT INTO permissions (code, module, action, description) VALUES
('MATERIAL_READ', 'Materials', 'READ', 'Read materials'),
('MATERIAL_CREATE', 'Materials', 'CREATE', 'Create materials'),
('MATERIAL_UPDATE', 'Materials', 'UPDATE', 'Update materials'),
('INVENTORY_READ', 'Inventory', 'READ', 'Read inventory'),
('INVENTORY_CREATE', 'Inventory', 'CREATE', 'Create inventory movements'),
('SUPPLIER_READ', 'Suppliers', 'READ', 'Read suppliers'),
('SUPPLIER_CREATE', 'Suppliers', 'CREATE', 'Create suppliers'),
('SUPPLIER_UPDATE', 'Suppliers', 'UPDATE', 'Update suppliers'),
('PURCHASE_READ', 'Purchases', 'READ', 'Read purchases'),
('PURCHASE_CREATE', 'Purchases', 'CREATE', 'Create purchases'),
('PURCHASE_UPDATE', 'Purchases', 'UPDATE', 'Update purchases')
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
    'MATERIAL_READ', 'INVENTORY_READ', 'SUPPLIER_READ', 'SUPPLIER_CREATE',
    'SUPPLIER_UPDATE', 'PURCHASE_READ', 'PURCHASE_CREATE', 'PURCHASE_UPDATE'
)
WHERE r.name = 'MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN (
    'MATERIAL_READ', 'MATERIAL_CREATE', 'MATERIAL_UPDATE',
    'INVENTORY_READ', 'INVENTORY_CREATE',
    'SUPPLIER_READ', 'SUPPLIER_CREATE', 'SUPPLIER_UPDATE',
    'PURCHASE_READ', 'PURCHASE_CREATE', 'PURCHASE_UPDATE'
)
WHERE r.name = 'WAREHOUSE_MANAGER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code IN ('MATERIAL_READ', 'INVENTORY_READ', 'INVENTORY_CREATE')
WHERE r.name = 'SUPERVISOR'
ON CONFLICT DO NOTHING;

INSERT INTO materials (sku, name, description, category, unit, current_stock, minimum_stock, reference_cost, status) VALUES
('MAT-CEM-001', 'Cemento Portland 42.5kg', 'Bolsa de cemento Portland para obra general.', 'Cementos', 'BAG', 95.000, 40.000, 32.50, 'ACTIVE'),
('MAT-ACO-001', 'Varilla corrugada 1/2', 'Varilla de acero corrugado para estructuras.', 'Acero', 'UNIT', 260.000, 80.000, 18.00, 'ACTIVE'),
('MAT-LAD-001', 'Ladrillo King Kong', 'Ladrillo estructural para muros.', 'Albanileria', 'UNIT', 2200.000, 500.000, 0.95, 'ACTIVE'),
('MAT-PIN-001', 'Pintura latex blanco 1 galon', 'Pintura blanca para acabados interiores.', 'Acabados', 'GALLON', 10.000, 12.000, 48.00, 'ACTIVE'),
('MAT-ELE-001', 'Cable THW 12 AWG', 'Cable electrico THW 12 AWG.', 'Electricidad', 'M', 370.000, 100.000, 2.40, 'ACTIVE'),
('MAT-PVC-001', 'Tubo PVC 1/2', 'Tubo PVC para instalaciones sanitarias/electricas.', 'Instalaciones', 'UNIT', 70.000, 25.000, 6.30, 'ACTIVE'),
('MAT-ARE-001', 'Arena gruesa', 'Arena gruesa para concreto.', 'Agregados', 'M3', 18.000, 8.000, 75.00, 'ACTIVE'),
('MAT-PIE-001', 'Piedra chancada', 'Piedra chancada para mezcla.', 'Agregados', 'M3', 14.000, 8.000, 82.00, 'ACTIVE'),
('MAT-YES-001', 'Yeso de construccion', 'Bolsa de yeso para acabados.', 'Acabados', 'BAG', 7.000, 10.000, 21.00, 'ACTIVE'),
('MAT-CLA-001', 'Clavos de acero 2 pulgadas', 'Clavos de acero para carpinteria y obra.', 'Ferreteria', 'KG', 24.000, 6.000, 9.50, 'ACTIVE')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO suppliers (name, document_number, email, phone, address, contact_name, status) VALUES
('Ferreteria El Constructor', 'SUP-1001', 'ventas@constructor.demo', '+51 910 111 111', 'Av. Obras 123, Lima', 'Marco Silva', 'ACTIVE'),
('Distribuidora Andina de Cementos', 'SUP-1002', 'pedidos@andina-cementos.demo', '+51 910 222 222', 'Av. Cementos 540, Lima', 'Gabriela Nunez', 'ACTIVE'),
('Suministros Electricos Lima', 'SUP-1003', 'comercial@electricoslima.demo', '+51 910 333 333', 'Jr. Energia 210, Lima', 'Oscar Farias', 'ACTIVE'),
('Pinturas y Acabados Sur', 'SUP-1004', 'contacto@acabadossur.demo', '+51 910 444 444', 'Calle Color 88, Lima', 'Patricia Mora', 'ACTIVE'),
('Deposito San Martin', 'SUP-1005', 'almacen@sanmartin.demo', '+51 910 555 555', 'Panamericana Sur Km 22, Lima', 'Cesar Bravo', 'ACTIVE')
ON CONFLICT (document_number) DO NOTHING;

INSERT INTO purchases (supplier_id, project_id, purchase_number, purchase_date, status, subtotal, tax, total, notes, created_by, received_at, received_by)
SELECT s.id, p.id, 'PUR-2026-001', DATE '2026-05-06', 'RECEIVED', 5150.00, 927.00, 6077.00,
       'Compra de cemento y ladrillos para Remodelacion Oficina Central', NULL, TIMESTAMP '2026-05-06 10:30:00', NULL
FROM suppliers s, projects p
WHERE s.document_number = 'SUP-1002' AND p.code = 'PRJ-2026-001'
ON CONFLICT (purchase_number) DO NOTHING;

INSERT INTO purchases (supplier_id, project_id, purchase_number, purchase_date, status, subtotal, tax, total, notes, created_by, received_at, received_by)
SELECT s.id, p.id, 'PUR-2026-002', DATE '2026-06-12', 'RECEIVED', 720.00, 129.60, 849.60,
       'Compra de cableado y tubos PVC para Local Comercial Alameda', NULL, TIMESTAMP '2026-06-12 09:15:00', NULL
FROM suppliers s, projects p
WHERE s.document_number = 'SUP-1003' AND p.code = 'PRJ-2026-003'
ON CONFLICT (purchase_number) DO NOTHING;

INSERT INTO purchases (supplier_id, project_id, purchase_number, purchase_date, status, subtotal, tax, total, notes, created_by, received_at, received_by)
SELECT s.id, p.id, 'PUR-2026-003', DATE '2026-03-10', 'RECEIVED', 960.00, 172.80, 1132.80,
       'Compra de pintura para Mantenimiento Fachada San Miguel', NULL, TIMESTAMP '2026-03-10 15:00:00', NULL
FROM suppliers s, projects p
WHERE s.document_number = 'SUP-1004' AND p.code = 'PRJ-2026-004'
ON CONFLICT (purchase_number) DO NOTHING;

INSERT INTO purchases (supplier_id, project_id, purchase_number, purchase_date, status, subtotal, tax, total, notes, created_by)
SELECT s.id, p.id, 'PUR-2026-004', DATE '2026-06-20', 'ORDERED', 3600.00, 648.00, 4248.00,
       'Compra de varillas para Vivienda Familiar Rojas', NULL
FROM suppliers s, projects p
WHERE s.document_number = 'SUP-1001' AND p.code = 'PRJ-2026-002'
ON CONFLICT (purchase_number) DO NOTHING;

INSERT INTO purchase_items (purchase_id, material_id, description, quantity, unit_cost, total)
SELECT p.id, m.id, m.name, 80.000, 32.50, 2600.00 FROM purchases p, materials m
WHERE p.purchase_number = 'PUR-2026-001' AND m.sku = 'MAT-CEM-001'
ON CONFLICT DO NOTHING;

INSERT INTO purchase_items (purchase_id, material_id, description, quantity, unit_cost, total)
SELECT p.id, m.id, m.name, 2000.000, 1.275, 2550.00 FROM purchases p, materials m
WHERE p.purchase_number = 'PUR-2026-001' AND m.sku = 'MAT-LAD-001'
ON CONFLICT DO NOTHING;

INSERT INTO purchase_items (purchase_id, material_id, description, quantity, unit_cost, total)
SELECT p.id, m.id, m.name, 300.000, 2.40, 720.00 FROM purchases p, materials m
WHERE p.purchase_number = 'PUR-2026-002' AND m.sku = 'MAT-ELE-001'
ON CONFLICT DO NOTHING;

INSERT INTO purchase_items (purchase_id, material_id, description, quantity, unit_cost, total)
SELECT p.id, m.id, m.name, 20.000, 48.00, 960.00 FROM purchases p, materials m
WHERE p.purchase_number = 'PUR-2026-003' AND m.sku = 'MAT-PIN-001'
ON CONFLICT DO NOTHING;

INSERT INTO purchase_items (purchase_id, material_id, description, quantity, unit_cost, total)
SELECT p.id, m.id, m.name, 200.000, 18.00, 3600.00 FROM purchases p, materials m
WHERE p.purchase_number = 'PUR-2026-004' AND m.sku = 'MAT-ACO-001'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.project_id, p.id, 'IN', 80.000, 32.50, 2600.00, 'Purchase received: PUR-2026-001', DATE '2026-05-06', p.received_by, 15.000, 95.000
FROM materials m, purchases p
WHERE m.sku = 'MAT-CEM-001' AND p.purchase_number = 'PUR-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.project_id, p.id, 'IN', 2000.000, 1.275, 2550.00, 'Purchase received: PUR-2026-001', DATE '2026-05-06', p.received_by, 200.000, 2200.000
FROM materials m, purchases p
WHERE m.sku = 'MAT-LAD-001' AND p.purchase_number = 'PUR-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.project_id, p.id, 'IN', 300.000, 2.40, 720.00, 'Purchase received: PUR-2026-002', DATE '2026-06-12', p.received_by, 150.000, 450.000
FROM materials m, purchases p
WHERE m.sku = 'MAT-ELE-001' AND p.purchase_number = 'PUR-2026-002'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.project_id, p.id, 'IN', 20.000, 48.00, 960.00, 'Purchase received: PUR-2026-003', DATE '2026-03-10', p.received_by, 15.000, 35.000
FROM materials m, purchases p
WHERE m.sku = 'MAT-PIN-001' AND p.purchase_number = 'PUR-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.id, NULL, 'OUT', 25.000, 32.50, 812.50, 'Salida de cemento hacia proyecto activo', DATE '2026-05-18', NULL, 120.000, 95.000
FROM materials m, projects p
WHERE m.sku = 'MAT-CEM-001' AND p.code = 'PRJ-2026-001'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, p.id, NULL, 'OUT', 80.000, 2.40, 192.00, 'Salida de cable hacia proyecto activo', DATE '2026-06-16', NULL, 450.000, 370.000
FROM materials m, projects p
WHERE m.sku = 'MAT-ELE-001' AND p.code = 'PRJ-2026-003'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, NULL, NULL, 'LOSS', 5.000, 48.00, 240.00, 'Material dañado durante traslado', DATE '2026-03-16', NULL, 15.000, 10.000
FROM materials m
WHERE m.sku = 'MAT-PIN-001'
ON CONFLICT DO NOTHING;

INSERT INTO inventory_movements (material_id, project_id, purchase_id, type, quantity, unit_cost, total_cost, reason, movement_date, created_by, stock_before, stock_after)
SELECT m.id, NULL, NULL, 'ADJUSTMENT', 7.000, 21.00, 147.00, 'Ajuste por conteo fisico de almacen', DATE '2026-06-18', NULL, 9.000, 7.000
FROM materials m
WHERE m.sku = 'MAT-YES-001'
ON CONFLICT DO NOTHING;
