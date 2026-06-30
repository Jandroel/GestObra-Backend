CREATE TABLE materials (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sku VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(600),
    category VARCHAR(100),
    unit VARCHAR(30) NOT NULL,
    current_stock NUMERIC(14, 3) NOT NULL DEFAULT 0,
    minimum_stock NUMERIC(14, 3) NOT NULL DEFAULT 0,
    reference_cost NUMERIC(14, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_materials_current_stock_non_negative CHECK (current_stock >= 0),
    CONSTRAINT ck_materials_minimum_stock_non_negative CHECK (minimum_stock >= 0),
    CONSTRAINT ck_materials_reference_cost_non_negative CHECK (reference_cost >= 0)
);

CREATE TABLE suppliers (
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

CREATE TABLE purchases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    project_id UUID REFERENCES projects(id),
    purchase_number VARCHAR(60) NOT NULL UNIQUE,
    purchase_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    subtotal NUMERIC(14, 2) NOT NULL DEFAULT 0,
    tax NUMERIC(14, 2) NOT NULL DEFAULT 0,
    total NUMERIC(14, 2) NOT NULL DEFAULT 0,
    notes VARCHAR(800),
    created_by UUID REFERENCES users(id),
    received_at TIMESTAMP,
    received_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_purchases_subtotal_non_negative CHECK (subtotal >= 0),
    CONSTRAINT ck_purchases_tax_non_negative CHECK (tax >= 0),
    CONSTRAINT ck_purchases_total_non_negative CHECK (total >= 0)
);

CREATE TABLE purchase_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_id UUID NOT NULL REFERENCES purchases(id) ON DELETE CASCADE,
    material_id UUID NOT NULL REFERENCES materials(id),
    description VARCHAR(240) NOT NULL,
    quantity NUMERIC(14, 3) NOT NULL,
    unit_cost NUMERIC(14, 2) NOT NULL,
    total NUMERIC(14, 2) NOT NULL,
    CONSTRAINT ck_purchase_items_quantity_positive CHECK (quantity > 0),
    CONSTRAINT ck_purchase_items_unit_cost_non_negative CHECK (unit_cost >= 0),
    CONSTRAINT ck_purchase_items_total_non_negative CHECK (total >= 0)
);

CREATE TABLE inventory_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    material_id UUID NOT NULL REFERENCES materials(id),
    project_id UUID REFERENCES projects(id),
    purchase_id UUID REFERENCES purchases(id),
    type VARCHAR(30) NOT NULL,
    quantity NUMERIC(14, 3) NOT NULL,
    unit_cost NUMERIC(14, 2) NOT NULL,
    total_cost NUMERIC(14, 2) NOT NULL,
    reason VARCHAR(500),
    movement_date DATE NOT NULL,
    created_by UUID REFERENCES users(id),
    stock_before NUMERIC(14, 3) NOT NULL,
    stock_after NUMERIC(14, 3) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_inventory_movements_quantity_positive CHECK (quantity > 0),
    CONSTRAINT ck_inventory_movements_unit_cost_non_negative CHECK (unit_cost >= 0),
    CONSTRAINT ck_inventory_movements_total_cost_non_negative CHECK (total_cost >= 0),
    CONSTRAINT ck_inventory_movements_stock_before_non_negative CHECK (stock_before >= 0),
    CONSTRAINT ck_inventory_movements_stock_after_non_negative CHECK (stock_after >= 0)
);

CREATE INDEX idx_materials_status ON materials(status);
CREATE INDEX idx_materials_category ON materials(category);
CREATE INDEX idx_suppliers_status ON suppliers(status);
CREATE INDEX idx_purchases_status ON purchases(status);
CREATE INDEX idx_purchases_supplier_id ON purchases(supplier_id);
CREATE INDEX idx_purchases_project_id ON purchases(project_id);
CREATE INDEX idx_purchase_items_purchase_id ON purchase_items(purchase_id);
CREATE INDEX idx_purchase_items_material_id ON purchase_items(material_id);
CREATE INDEX idx_inventory_movements_material_id ON inventory_movements(material_id);
CREATE INDEX idx_inventory_movements_project_id ON inventory_movements(project_id);
CREATE INDEX idx_inventory_movements_purchase_id ON inventory_movements(purchase_id);
CREATE INDEX idx_inventory_movements_type ON inventory_movements(type);
CREATE INDEX idx_inventory_movements_movement_date ON inventory_movements(movement_date);
