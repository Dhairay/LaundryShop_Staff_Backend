-- Complete Clean Slate Database Script
-- Keeps ONLY SuperAdmin ('admin' / 'password123') and Static Catalog/System Data
-- Completely wipes branches, orders, customers, delivery tasks, delivery agents, payments, and staff/admins

BEGIN;

-- 1. Unlink foreign keys before deleting
UPDATE branches SET admin_user_id = NULL;
UPDATE users SET branch_id = NULL;

-- 2. Delete non-superadmin users and user roles
DELETE FROM user_roles WHERE user_id != 'a0000000-0000-0000-0000-000000000001';
DELETE FROM users WHERE id != 'a0000000-0000-0000-0000-000000000001';

-- 3. Ensure 'admin' user has ONLY role 1 (SUPER_ADMIN)
DELETE FROM user_roles WHERE user_id = 'a0000000-0000-0000-0000-000000000001';
INSERT INTO user_roles (user_id, role_id) VALUES ('a0000000-0000-0000-0000-000000000001', 1);

-- 4. Reset SuperAdmin user record (branch_id NULL, active = true, verified BCrypt for 'password123')
UPDATE users 
SET active = true, 
    branch_id = NULL,
    full_name = 'Enterprise Super Admin',
    password_hash = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi'
WHERE id = 'a0000000-0000-0000-0000-000000000001';

-- 5. Prepare master static prices under branch_id = 'DEFAULT' from any existing prices
INSERT INTO price_configurations (id, branch_id, service_id, base_price, effective_from, active, created_at)
SELECT gen_random_uuid(), 'DEFAULT', service_id, base_price, now(), true, now()
FROM (
    SELECT DISTINCT ON (service_id) service_id, base_price 
    FROM price_configurations 
    ORDER BY service_id, effective_from DESC
) p
ON CONFLICT (service_id, branch_id) DO UPDATE 
SET base_price = EXCLUDED.base_price, active = true;

-- Remove all branch-specific pricing rows (BRANCH-001, BRANCH-002, etc.)
DELETE FROM price_configurations WHERE branch_id != 'DEFAULT';

-- 6. Truncate branches table
TRUNCATE TABLE branches CASCADE;

-- 7. Truncate operational and transactional tables
TRUNCATE TABLE order_items CASCADE;
TRUNCATE TABLE order_status_history CASCADE;
TRUNCATE TABLE order_outbox_events CASCADE;
TRUNCATE TABLE orders CASCADE;

TRUNCATE TABLE delivery_task_history CASCADE;
TRUNCATE TABLE delivery_tasks CASCADE;
TRUNCATE TABLE delivery_agents CASCADE;

TRUNCATE TABLE customer_addresses CASCADE;
TRUNCATE TABLE customers CASCADE;

TRUNCATE TABLE payment_transactions CASCADE;
TRUNCATE TABLE payment_records CASCADE;

TRUNCATE TABLE notification_logs CASCADE;

COMMIT;
