# Laundry Management Platform (`laundry_db`) — Entity-Relationship Diagram

Relational diagram generated from [`schema.sql`](./schema.sql) covering all **27 PostgreSQL tables** across the 8 Spring Boot microservices.

> [!NOTE]
> **Line Notation in Diagrams**
> - **Solid lines (`||--o{`)**: Enforced PostgreSQL `FOREIGN KEY` constraints (`FK CONSTRAINT` in `schema.sql`).
> - **Dashed lines (`||..o{`)**: Cross-service logical references (linked by ID/code across microservice boundaries without a database FK constraint).

---

## 1. Master Relational Overview (All 27 Tables)

```mermaid
erDiagram
    %% Auth & Branches
    branches {
        varchar id PK
        varchar name
        varchar code UK
        uuid admin_user_id FK
        boolean active
    }
    users {
        uuid id PK
        varchar branch_id
        varchar username UK
        varchar email UK
        varchar phone UK
        varchar full_name
        boolean active
    }
    roles {
        int id PK
        varchar roles UK
        varchar description
    }
    user_roles {
        uuid user_id PK
        int role_id PK
    }

    %% Catalog & Pricing
    service_categories {
        uuid id PK
        varchar name
        int display_order
        boolean active
    }
    services {
        uuid id PK
        uuid category_id FK
        varchar name
        varchar service_type
        varchar piece_type
        boolean active
    }
    price_configurations {
        uuid id PK
        varchar branch_id
        uuid service_id FK
        numeric base_price
        boolean active
    }

    %% Inventory & Supplies
    inventory_items {
        uuid id PK
        varchar sku UK
        varchar name
        varchar category
        varchar unit
        numeric unit_cost
        boolean active
    }
    branch_stocks {
        uuid id PK
        varchar branch_id
        uuid item_id FK
        numeric quantity
        numeric reorder_threshold
    }
    inventory_transfers {
        uuid id PK
        varchar transfer_number UK
        varchar source_branch_id
        varchar target_branch_id
        uuid item_id FK
        numeric quantity
        varchar status
    }
    stock_transactions {
        uuid id PK
        varchar branch_id
        uuid item_id FK
        varchar transaction_type
        numeric quantity_change
        numeric balance_after
    }

    %% Customers
    customers {
        uuid id PK
        varchar branch_id
        varchar first_name
        varchar phone UK
        varchar customer_type
        int total_orders_count
        numeric total_spent
        boolean active
    }
    customer_addresses {
        uuid id PK
        uuid customer_id FK
        varchar address_label
        varchar city
        varchar pincode
        boolean default_address
    }

    %% Orders & Coupons
    orders {
        uuid id PK
        varchar order_number UK
        varchar branch_id
        uuid customer_id
        varchar current_status
        varchar payment_status
        numeric total_amount
        varchar coupon_code
    }
    order_items {
        uuid id PK
        uuid order_id FK
        uuid service_id
        varchar item_name_snapshot
        int quantity
        numeric subtotal
    }
    order_status_history {
        uuid id PK
        uuid order_id FK
        varchar previous_status
        varchar new_status
        varchar changed_by
    }
    order_outbox_events {
        uuid id PK
        varchar aggregate_type
        varchar aggregate_id
        varchar event_type
        varchar status
    }
    coupons {
        uuid id PK
        varchar code UK
        varchar discount_type
        numeric discount_value
        varchar applicable_branch_id
        boolean is_super_coupon
        int min_customer_order_count
        boolean active
    }
    coupon_usages {
        uuid id PK
        uuid coupon_id
        varchar coupon_code
        uuid order_id
        uuid customer_id
        numeric discount_applied
    }

    %% Delivery
    delivery_agents {
        uuid id PK
        varchar branch_id
        uuid user_id UK
        varchar full_name
        varchar phone UK
        varchar status
    }
    delivery_tasks {
        uuid id PK
        varchar task_number UK
        uuid order_id
        uuid delivery_agent_id FK
        varchar task_type
        varchar status
    }
    delivery_task_history {
        uuid id PK
        uuid task_id FK
        varchar previous_status
        varchar new_status
    }

    %% Payments & Expenses
    payment_records {
        uuid id PK
        uuid order_id
        varchar order_number
        numeric amount
        varchar provider
        varchar status
        varchar idempotency_key UK
    }
    payment_transactions {
        uuid id PK
        uuid payment_record_id FK
        varchar gateway_transaction_id UK
        boolean signature_verified
    }
    expenses {
        uuid id PK
        varchar branch_id
        varchar category
        varchar title
        numeric amount
        date expense_date
        varchar payment_mode
    }

    %% Notifications
    notification_templates {
        varchar id PK
        varchar channel
        varchar whatsapp_template_name
        boolean active
    }
    notification_logs {
        uuid id PK
        uuid order_id
        varchar recipient_phone
        varchar template_id
        varchar status
    }

    %% Enforced PostgreSQL Foreign Keys (Solid)
    users ||--o{ branches : "manages_admin_user_id"
    users ||--o{ user_roles : "has_user_id"
    roles ||--o{ user_roles : "assigned_role_id"
    service_categories ||--o{ services : "contains_category_id"
    services ||--o{ price_configurations : "priced_by_service_id"
    inventory_items ||--o{ branch_stocks : "stocked_as_item_id"
    inventory_items ||--o{ inventory_transfers : "transferred_as_item_id"
    inventory_items ||--o{ stock_transactions : "audited_as_item_id"
    customers ||--o{ customer_addresses : "owns_customer_id"
    orders ||--o{ order_items : "contains_order_id"
    orders ||--o{ order_status_history : "tracks_order_id"
    payment_records ||--o{ payment_transactions : "logs_payment_record_id"
    delivery_agents ||--o{ delivery_tasks : "assigned_delivery_agent_id"
    delivery_tasks ||--o{ delivery_task_history : "tracks_task_id"

    %% Cross-Service Logical References (Dashed)
    branches ||..o{ users : "branch_id"
    branches ||..o{ price_configurations : "branch_id"
    branches ||..o{ branch_stocks : "branch_id"
    branches ||..o{ inventory_transfers : "source_and_target_branch"
    branches ||..o{ stock_transactions : "branch_id"
    branches ||..o{ customers : "branch_id"
    branches ||..o{ orders : "branch_id"
    branches ||..o{ coupons : "applicable_branch_id"
    branches ||..o{ delivery_agents : "branch_id"
    branches ||..o{ expenses : "branch_id"

    customers ||..o{ orders : "customer_id"
    services ||..o{ order_items : "service_id"
    orders ||..o{ order_outbox_events : "aggregate_id"
    coupons ||..o{ coupon_usages : "coupon_id"
    orders ||..o{ coupon_usages : "order_id"
    customers ||..o{ coupon_usages : "customer_id"
    users ||..o| delivery_agents : "user_id"
    orders ||..o{ delivery_tasks : "order_id"
    orders ||..o{ payment_records : "order_id"
    orders ||..o{ notification_logs : "order_id"
    notification_templates ||..o{ notification_logs : "template_id"
```

---

## 2. Domain Sub-Diagrams (Detailed Columns)

### A. Auth, RBAC & Multi-Branch Governance (`auth-service`)

```mermaid
erDiagram
    branches {
        varchar id PK "50 chars e.g. BRANCH-001"
        varchar name "150 chars"
        varchar code UK "50 chars e.g. ZIRAKPUR"
        text address
        varchar phone "20 chars"
        varchar email "150 chars"
        uuid admin_user_id FK "nullable ON DELETE SET NULL"
        double latitude
        double longitude
        text service_pincodes
        double max_delivery_radius_km
        boolean active
        timestamp created_at
        timestamp updated_at
    }
    users {
        uuid id PK
        varchar branch_id "50 chars nullable"
        varchar username UK "100 chars"
        varchar email UK "150 chars nullable"
        varchar phone UK "20 chars"
        varchar password_hash "255 chars"
        varchar full_name "150 chars"
        boolean active
        timestamp created_at
        timestamp updated_at
        bigint version
    }
    roles {
        int id PK "SERIAL"
        varchar roles UK "SUPER_ADMIN ADMIN STAFF DELIVERY_AGENT"
        varchar description "255 chars"
    }
    user_roles {
        uuid user_id PK
        int role_id PK
    }

    users ||--o{ branches : "admin_user_id ON DELETE SET NULL"
    users ||--o{ user_roles : "ON DELETE CASCADE"
    roles ||--o{ user_roles : "ON DELETE CASCADE"
    branches ||..o{ users : "logical branch_id"
```

### B. Catalog, Pricing & Supply Inventory (`catalog-service`)

```mermaid
erDiagram
    service_categories {
        uuid id PK
        varchar name "100 chars"
        text description
        int display_order
        boolean active
        timestamp created_at
    }
    services {
        uuid id PK
        uuid category_id FK
        varchar name "150 chars"
        varchar service_type "100 chars"
        varchar piece_type "50 chars"
        text description
        boolean active
        timestamp created_at
        timestamp updated_at
    }
    price_configurations {
        uuid id PK
        varchar branch_id "UK with service_id"
        uuid service_id FK
        numeric base_price "numeric(10,2)"
        timestamp effective_from
        timestamp effective_to
        boolean active
        timestamp created_at
    }
    inventory_items {
        uuid id PK
        varchar sku UK "64 chars"
        varchar name "150 chars"
        varchar category "50 chars"
        varchar unit "30 chars"
        numeric unit_cost "numeric(10,2)"
        numeric default_min_alert_level "numeric(10,2)"
        text description
        boolean active
        timestamp created_at
        timestamp updated_at
    }
    branch_stocks {
        uuid id PK
        varchar branch_id "UK with item_id"
        uuid item_id FK
        numeric quantity "numeric(12,2)"
        numeric reorder_threshold "numeric(10,2)"
        timestamp last_restocked_at
        timestamp created_at
        timestamp updated_at
    }
    inventory_transfers {
        uuid id PK
        varchar transfer_number UK "64 chars"
        varchar source_branch_id "50 chars"
        varchar target_branch_id "50 chars"
        uuid item_id FK
        numeric quantity "numeric(12,2)"
        varchar status "REQUESTED PENDING IN_TRANSIT COMPLETED"
        varchar initiated_by
        varchar completed_by
        text notes
        timestamp created_at
        timestamp completed_at
    }
    stock_transactions {
        uuid id PK
        varchar branch_id "50 chars"
        uuid item_id FK
        varchar transaction_type "40 chars"
        numeric quantity_change "numeric(12,2)"
        numeric balance_after "numeric(12,2)"
        varchar performed_by
        varchar reference_number
        text remarks
        timestamp created_at
    }

    service_categories ||--o{ services : "category_id ON DELETE CASCADE"
    services ||--o{ price_configurations : "service_id ON DELETE CASCADE"
    inventory_items ||--o{ branch_stocks : "item_id"
    inventory_items ||--o{ inventory_transfers : "item_id"
    inventory_items ||--o{ stock_transactions : "item_id"
```

### C. Customers, Orders & Coupons (`customer-service` + `order-service`)

```mermaid
erDiagram
    customers {
        uuid id PK
        varchar branch_id
        varchar first_name
        varchar last_name
        varchar phone UK
        varchar email
        varchar customer_type
        text notes
        int total_orders_count
        numeric total_spent "numeric(12,2)"
        boolean active
        timestamp created_at
        timestamp updated_at
        bigint version
    }
    customer_addresses {
        uuid id PK
        uuid customer_id FK
        varchar address_label
        text flat_building
        text street_area
        varchar landmark
        varchar city
        varchar pincode
        numeric latitude
        numeric longitude
        boolean default_address
        timestamp created_at
    }
    orders {
        uuid id PK
        varchar order_number UK
        varchar branch_id
        uuid customer_id
        varchar customer_name
        varchar customer_phone
        varchar customer_type
        varchar order_source
        varchar current_status
        varchar payment_status
        text pickup_address_text
        text drop_address_text
        boolean pickup_required
        boolean drop_required
        numeric subtotal "numeric(12,2)"
        numeric discount_amount
        numeric tax_amount
        numeric delivery_charge
        numeric total_amount "numeric(12,2)"
        varchar coupon_code
        varchar created_by
        varchar updated_by
        timestamp created_at
        timestamp updated_at
        bigint version
    }
    order_items {
        uuid id PK
        uuid order_id FK
        uuid service_id
        varchar category_name_snapshot
        varchar item_name_snapshot
        varchar service_type_snapshot
        numeric unit_price_snapshot
        int quantity
        numeric subtotal
        text notes
        timestamp created_at
    }
    order_status_history {
        uuid id PK
        uuid order_id FK
        varchar previous_status
        varchar new_status
        text remarks
        varchar changed_by
        timestamp created_at
    }
    order_outbox_events {
        uuid id PK
        varchar aggregate_type
        varchar aggregate_id
        varchar event_type
        text payload_json
        varchar status
        int retry_count
        timestamp created_at
        timestamp published_at
    }
    coupons {
        uuid id PK
        varchar code UK
        varchar title
        text description
        varchar discount_type
        numeric discount_value
        numeric min_order_value
        numeric max_discount_amount
        varchar applicable_branch_id
        boolean is_super_coupon
        int min_customer_order_count
        timestamp valid_from
        timestamp valid_until
        int usage_limit_total
        int usage_limit_per_customer
        int times_used
        boolean active
        timestamp created_at
        timestamp updated_at
    }
    coupon_usages {
        uuid id PK
        uuid coupon_id
        varchar coupon_code
        uuid order_id
        varchar order_number
        uuid customer_id
        varchar customer_phone
        numeric discount_applied
        timestamp created_at
    }

    customers ||--o{ customer_addresses : "customer_id ON DELETE CASCADE"
    orders ||--o{ order_items : "order_id ON DELETE CASCADE"
    orders ||--o{ order_status_history : "order_id ON DELETE CASCADE"
    customers ||..o{ orders : "customer_id"
    orders ||..o{ order_outbox_events : "aggregate_id"
    coupons ||..o{ coupon_usages : "coupon_id"
    orders ||..o{ coupon_usages : "order_id"
    customers ||..o{ coupon_usages : "customer_id"
```

### D. Delivery, Payments, Expenses & Notifications (`delivery-service` + `payment-service` + `notification-service`)

```mermaid
erDiagram
    delivery_agents {
        uuid id PK
        varchar branch_id
        uuid user_id UK
        varchar full_name
        varchar phone UK
        varchar vehicle_number
        varchar status "ON_DUTY OFF_DUTY INACTIVE"
        timestamp created_at
        timestamp updated_at
    }
    delivery_tasks {
        uuid id PK
        varchar task_number UK
        uuid order_id
        varchar order_number
        varchar task_type "PICKUP DROP"
        uuid delivery_agent_id FK
        varchar status
        varchar customer_name
        varchar customer_phone
        text address_text
        timestamp scheduled_slot_start
        timestamp scheduled_slot_end
        timestamp actual_completion_time
        varchar cancellation_reason
        timestamp created_at
        timestamp updated_at
    }
    delivery_task_history {
        uuid id PK
        uuid task_id FK
        varchar previous_status
        varchar new_status
        numeric latitude
        numeric longitude
        varchar remarks
        varchar updated_by
        timestamp created_at
    }
    payment_records {
        uuid id PK
        uuid order_id
        varchar order_number
        numeric amount "numeric(12,2)"
        varchar currency
        varchar provider
        varchar gateway_order_id
        varchar gateway_payment_link_id UK
        text gateway_payment_link_url
        varchar status
        varchar payment_method
        varchar idempotency_key UK
        timestamp created_at
        timestamp updated_at
        bigint version
    }
    payment_transactions {
        uuid id PK
        uuid payment_record_id FK
        varchar gateway_transaction_id UK
        text raw_webhook_payload
        boolean signature_verified
        timestamp event_timestamp
        timestamp created_at
    }
    expenses {
        uuid id PK
        varchar branch_id
        varchar category
        varchar title
        numeric amount "numeric(12,2)"
        date expense_date
        varchar payment_mode
        varchar vendor_name
        varchar reference_number
        varchar recorded_by
        text notes
        timestamp created_at
        timestamp updated_at
    }
    notification_templates {
        varchar id PK
        varchar channel
        varchar whatsapp_template_name
        varchar language_code
        text content_template
        boolean active
        timestamp created_at
    }
    notification_logs {
        uuid id PK
        uuid order_id
        varchar order_number
        varchar recipient_phone
        varchar template_id
        text rendered_message
        varchar provider
        varchar provider_message_id
        varchar status
        text error_message
        int retry_count
        timestamp created_at
        timestamp updated_at
    }

    delivery_agents ||--o{ delivery_tasks : "delivery_agent_id"
    delivery_tasks ||--o{ delivery_task_history : "task_id ON DELETE CASCADE"
    payment_records ||--o{ payment_transactions : "payment_record_id ON DELETE CASCADE"
    notification_templates ||..o{ notification_logs : "template_id"
```

---

## 3. Constraint Summary

| Table | Primary Key | Unique Constraints | Enforced Foreign Keys |
| :--- | :--- | :--- | :--- |
| `branches` | `id` | `code` | `admin_user_id → users(id)` |
| `users` | `id` | `username`, `email`, `phone` | — |
| `roles` | `id` | `roles` | — |
| `user_roles` | `(user_id, role_id)` | — | `user_id → users(id)`, `role_id → roles(id)` |
| `service_categories` | `id` | — | — |
| `services` | `id` | — | `category_id → service_categories(id)` |
| `price_configurations` | `id` | `(service_id, branch_id)` | `service_id → services(id)` |
| `inventory_items` | `id` | `sku` | — |
| `branch_stocks` | `id` | `(branch_id, item_id)` | `item_id → inventory_items(id)` |
| `inventory_transfers` | `id` | `transfer_number` | `item_id → inventory_items(id)` |
| `stock_transactions` | `id` | — | `item_id → inventory_items(id)` |
| `customers` | `id` | `phone` | — |
| `customer_addresses` | `id` | — | `customer_id → customers(id)` |
| `orders` | `id` | `order_number` | — |
| `order_items` | `id` | — | `order_id → orders(id)` |
| `order_status_history` | `id` | — | `order_id → orders(id)` |
| `order_outbox_events` | `id` | — | — |
| `coupons` | `id` | `code` | — |
| `coupon_usages` | `id` | — | — |
| `delivery_agents` | `id` | `phone`, `user_id` | — |
| `delivery_tasks` | `id` | `task_number` | `delivery_agent_id → delivery_agents(id)` |
| `delivery_task_history` | `id` | — | `task_id → delivery_tasks(id)` |
| `payment_records` | `id` | `gateway_payment_link_id`, `idempotency_key` | — |
| `payment_transactions` | `id` | `gateway_transaction_id` | `payment_record_id → payment_records(id)` |
| `expenses` | `id` | — | — |
| `notification_templates` | `id` | — | — |
| `notification_logs` | `id` | — | — |
