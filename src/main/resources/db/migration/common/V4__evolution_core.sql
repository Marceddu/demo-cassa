-- 1. Extend sales_sessions with explicit lifecycle & daily customer counter
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'OPEN';
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS business_date DATE;
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS notes VARCHAR(500);
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS closed_by VARCHAR(100);
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS last_daily_number BIGINT NOT NULL DEFAULT 0;
ALTER TABLE sales_sessions ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

UPDATE sales_sessions
SET status = CASE WHEN active = TRUE THEN 'OPEN' ELSE 'CLOSED' END;

INSERT INTO sales_sessions (name, active, status)
SELECT 'Sessione di default', TRUE, 'OPEN'
WHERE NOT EXISTS (SELECT 1 FROM sales_sessions);

CREATE TABLE IF NOT EXISTS sales_session_locks (
    id INTEGER PRIMARY KEY,
    active_session_id BIGINT NULL,
    CONSTRAINT fk_ssl_active_session FOREIGN KEY (active_session_id) REFERENCES sales_sessions(id)
);

INSERT INTO sales_session_locks (id, active_session_id)
SELECT 1, (SELECT MAX(id) FROM sales_sessions WHERE status = 'OPEN')
WHERE NOT EXISTS (SELECT 1 FROM sales_session_locks WHERE id = 1);

-- 2. Extend kitchens for per-kitchen offline ESC/POS printing
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS printer_host VARCHAR(120);
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS printer_port INTEGER NOT NULL DEFAULT 9100;
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS printer_copies INTEGER NOT NULL DEFAULT 2;
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS printer_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS receipt_columns INTEGER NOT NULL DEFAULT 32;
ALTER TABLE kitchens ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- 3. Session-scoped kitchen progressive sequences
CREATE TABLE IF NOT EXISTS kitchen_session_sequences (
    sales_session_id BIGINT NOT NULL,
    kitchen_id BIGINT NOT NULL,
    current_value BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (sales_session_id, kitchen_id),
    CONSTRAINT fk_kss_session FOREIGN KEY (sales_session_id) REFERENCES sales_sessions(id),
    CONSTRAINT fk_kss_kitchen FOREIGN KEY (kitchen_id) REFERENCES kitchens(id)
);

-- 4. Canonical customer_orders extensions (idempotency, public_id, session, soft-delete, totals)
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS public_id VARCHAR(36);
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(128);
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS request_hash VARCHAR(64);
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS daily_number BIGINT;
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'NEW';
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS gross_total_amount NUMERIC(12,2) NOT NULL DEFAULT 0;
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS deleted_reason VARCHAR(300);
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS previous_status VARCHAR(20);
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS restored_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE customer_orders ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

UPDATE customer_orders
SET sales_session_id = COALESCE(
    (SELECT MAX(id) FROM sales_sessions WHERE status = 'OPEN'),
    (SELECT MAX(id) FROM sales_sessions)
)
WHERE sales_session_id IS NULL;

UPDATE customer_orders
SET public_id = 'co-' || CAST(id AS VARCHAR(30))
WHERE public_id IS NULL;

UPDATE customer_orders
SET gross_total_amount = total_amount
WHERE gross_total_amount = 0 AND total_amount <> 0;

UPDATE customer_orders
SET total_amount = COALESCE((
    SELECT SUM(ko.kitchen_total_amount)
    FROM kitchen_orders ko
    WHERE ko.customer_order_id = customer_orders.id
      AND ko.status <> 'CANCELLED'
), 0);

UPDATE customer_orders
SET status = 'CANCELLED'
WHERE EXISTS (
    SELECT 1 FROM kitchen_orders ko WHERE ko.customer_order_id = customer_orders.id
) AND NOT EXISTS (
    SELECT 1 FROM kitchen_orders ko WHERE ko.customer_order_id = customer_orders.id AND ko.status <> 'CANCELLED'
);

ALTER TABLE customer_orders ALTER COLUMN sales_session_id SET NOT NULL;
ALTER TABLE customer_orders ALTER COLUMN public_id SET NOT NULL;

ALTER TABLE customer_orders ADD CONSTRAINT uk_customer_orders_public_id UNIQUE (public_id);
ALTER TABLE customer_orders ADD CONSTRAINT uk_customer_orders_idempotency UNIQUE (idempotency_key);
ALTER TABLE customer_orders ADD CONSTRAINT uk_customer_orders_daily UNIQUE (sales_session_id, daily_number);

CREATE INDEX IF NOT EXISTS idx_customer_orders_session_id ON customer_orders(sales_session_id);
CREATE INDEX IF NOT EXISTS idx_customer_orders_deleted_at ON customer_orders(deleted_at);
CREATE INDEX IF NOT EXISTS idx_customer_orders_created_at ON customer_orders(created_at);

-- 5. Extend kitchen_orders with session scope, restore metadata, and per-session unique progressive
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS sales_session_id BIGINT;
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS previous_status VARCHAR(20);
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS cancel_reason VARCHAR(300);
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS deleted_by_parent BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS restored_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE kitchen_orders ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

UPDATE kitchen_orders
SET sales_session_id = (
    SELECT co.sales_session_id
    FROM customer_orders co
    WHERE co.id = kitchen_orders.customer_order_id
)
WHERE sales_session_id IS NULL;

ALTER TABLE kitchen_orders ALTER COLUMN sales_session_id SET NOT NULL;
ALTER TABLE kitchen_orders ADD CONSTRAINT fk_kitchen_orders_sales_session FOREIGN KEY (sales_session_id) REFERENCES sales_sessions(id);

ALTER TABLE kitchen_orders DROP CONSTRAINT IF EXISTS uk_kitchen_orders_progressive;
ALTER TABLE kitchen_orders ADD CONSTRAINT uk_kitchen_orders_session_progressive UNIQUE (sales_session_id, kitchen_id, progressive_number);

CREATE INDEX IF NOT EXISTS idx_kitchen_orders_session_kitchen ON kitchen_orders(sales_session_id, kitchen_id);

INSERT INTO kitchen_session_sequences (sales_session_id, kitchen_id, current_value)
SELECT s.id, k.id, COALESCE((
    SELECT MAX(ko.progressive_number)
    FROM kitchen_orders ko
    WHERE ko.sales_session_id = s.id AND ko.kitchen_id = k.id
), 0)
FROM sales_sessions s
CROSS JOIN kitchens k
WHERE NOT EXISTS (
    SELECT 1 FROM kitchen_session_sequences kss
    WHERE kss.sales_session_id = s.id AND kss.kitchen_id = k.id
);

-- 6. Soft archive on dishes & order_options + kitchen snapshot on order_items_v2
ALTER TABLE dishes ADD COLUMN IF NOT EXISTS archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE dishes ADD COLUMN IF NOT EXISTS archived_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE dishes ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE order_options ADD COLUMN IF NOT EXISTS archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE order_options ADD COLUMN IF NOT EXISTS archived_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE order_options ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE order_items_v2 ADD COLUMN IF NOT EXISTS kitchen_name_snapshot VARCHAR(120);

UPDATE order_items_v2
SET kitchen_name_snapshot = (
    SELECT k.name FROM kitchens k WHERE k.id = order_items_v2.kitchen_id
)
WHERE kitchen_name_snapshot IS NULL;

-- 7. Persistent offline print queue
CREATE TABLE IF NOT EXISTS print_jobs (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    kitchen_order_id BIGINT NOT NULL,
    kitchen_id BIGINT NOT NULL,
    job_type VARCHAR(20) NOT NULL,
    copies INTEGER NOT NULL DEFAULT 2,
    copies_sent INTEGER NOT NULL DEFAULT 0,
    payload_text TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    attempts INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 5,
    next_attempt_at TIMESTAMP WITH TIME ZONE NULL,
    last_error VARCHAR(500) NULL,
    printed_at TIMESTAMP WITH TIME ZONE NULL,
    auto_dedup_key VARCHAR(80) NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_print_jobs_kitchen_order FOREIGN KEY (kitchen_order_id) REFERENCES kitchen_orders(id),
    CONSTRAINT fk_print_jobs_kitchen FOREIGN KEY (kitchen_id) REFERENCES kitchens(id),
    CONSTRAINT uk_print_jobs_auto_dedup UNIQUE (auto_dedup_key)
);

CREATE INDEX IF NOT EXISTS idx_print_jobs_status_next ON print_jobs(status, next_attempt_at);
CREATE INDEX IF NOT EXISTS idx_print_jobs_kitchen_order ON print_jobs(kitchen_order_id);

-- 8. Persistent statistics summaries, non-destructive baselines & menu snapshots
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS sales_session_id BIGINT NULL;
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS scope VARCHAR(20) NOT NULL DEFAULT 'EVENT';
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS session_name VARCHAR(120);
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS cancelled_orders BIGINT NOT NULL DEFAULT 0;
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS cancelled_revenue NUMERIC(12,2) NOT NULL DEFAULT 0;
ALTER TABLE stats_snapshots ADD COLUMN IF NOT EXISTS kitchen_breakdown TEXT;

ALTER TABLE stats_snapshots ADD CONSTRAINT fk_stats_snapshots_session FOREIGN KEY (sales_session_id) REFERENCES sales_sessions(id);

CREATE TABLE IF NOT EXISTS stats_baselines (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    scope VARCHAR(20) NOT NULL,
    sales_session_id BIGINT NULL,
    note VARCHAR(300) NULL,
    baseline_orders BIGINT NOT NULL DEFAULT 0,
    baseline_dishes BIGINT NOT NULL DEFAULT 0,
    baseline_revenue NUMERIC(12,2) NOT NULL DEFAULT 0,
    baseline_cancelled_orders BIGINT NOT NULL DEFAULT 0,
    baseline_cancelled_revenue NUMERIC(12,2) NOT NULL DEFAULT 0,
    baseline_kitchen_breakdown TEXT NOT NULL,
    baseline_dish_counters TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stats_baselines_session FOREIGN KEY (sales_session_id) REFERENCES sales_sessions(id)
);

CREATE INDEX IF NOT EXISTS idx_stats_baselines_scope_session ON stats_baselines(scope, sales_session_id, created_at);

CREATE TABLE IF NOT EXISTS menu_snapshots (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    sales_session_id BIGINT NULL,
    label VARCHAR(160) NOT NULL,
    items_json TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_menu_snapshots_session FOREIGN KEY (sales_session_id) REFERENCES sales_sessions(id)
);
