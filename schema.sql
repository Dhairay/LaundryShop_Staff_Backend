--
-- PostgreSQL database dump
--

-- Dumped from database version 16.7
-- Dumped by pg_dump version 16.7

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: branch_stocks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.branch_stocks (
    id uuid NOT NULL,
    branch_id character varying(50) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    last_restocked_at timestamp(6) with time zone,
    quantity numeric(12,2) NOT NULL,
    reorder_threshold numeric(10,2) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    item_id uuid NOT NULL
);


--
-- Name: branches; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.branches (
    id character varying(50) NOT NULL,
    name character varying(150) NOT NULL,
    code character varying(50) NOT NULL,
    address text,
    phone character varying(20),
    email character varying(150),
    admin_user_id uuid,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    latitude double precision,
    longitude double precision,
    service_pincodes text,
    max_delivery_radius_km double precision DEFAULT 15.0
);


--
-- Name: coupon_usages; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.coupon_usages (
    id uuid NOT NULL,
    coupon_code character varying(50) NOT NULL,
    coupon_id uuid NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    customer_id uuid,
    customer_phone character varying(20),
    discount_applied numeric(10,2) NOT NULL,
    order_id uuid NOT NULL,
    order_number character varying(64) NOT NULL
);


--
-- Name: coupons; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.coupons (
    id uuid NOT NULL,
    active boolean NOT NULL,
    applicable_branch_id character varying(50) NOT NULL,
    code character varying(50) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    description text,
    discount_type character varying(30) NOT NULL,
    discount_value numeric(10,2) NOT NULL,
    max_discount_amount numeric(10,2),
    min_order_value numeric(10,2) NOT NULL,
    times_used integer NOT NULL,
    title character varying(150) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    usage_limit_per_customer integer NOT NULL,
    usage_limit_total integer NOT NULL,
    valid_from timestamp(6) with time zone,
    valid_until timestamp(6) with time zone,
    is_super_coupon boolean DEFAULT false NOT NULL,
    min_customer_order_count integer DEFAULT 0 NOT NULL
);


--
-- Name: customer_addresses; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customer_addresses (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    address_label character varying(50) DEFAULT 'Home'::character varying NOT NULL,
    flat_building text NOT NULL,
    street_area text NOT NULL,
    landmark character varying(255),
    city character varying(100) DEFAULT 'Bengaluru'::character varying NOT NULL,
    pincode character varying(10) NOT NULL,
    latitude numeric(10,8),
    longitude numeric(11,8),
    default_address boolean DEFAULT false NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: customers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_id character varying(50) DEFAULT 'BRANCH-001'::character varying NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100),
    phone character varying(20) NOT NULL,
    email character varying(150),
    customer_type character varying(50) DEFAULT 'WALK_IN_CUSTOMER'::character varying NOT NULL,
    notes text,
    total_orders_count integer DEFAULT 0 NOT NULL,
    total_spent numeric(12,2) DEFAULT 0.00 NOT NULL,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    version bigint DEFAULT 0
);


--
-- Name: delivery_agents; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.delivery_agents (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_id character varying(50) DEFAULT 'BRANCH-001'::character varying NOT NULL,
    user_id uuid NOT NULL,
    full_name character varying(150) NOT NULL,
    phone character varying(20) NOT NULL,
    vehicle_number character varying(50),
    status character varying(50) DEFAULT 'ON_DUTY'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now()
);


--
-- Name: delivery_task_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.delivery_task_history (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    task_id uuid NOT NULL,
    previous_status character varying(50),
    new_status character varying(50) NOT NULL,
    latitude numeric(10,8),
    longitude numeric(11,8),
    remarks character varying(255),
    updated_by character varying(255),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: delivery_tasks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.delivery_tasks (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    task_number character varying(64) NOT NULL,
    order_id uuid NOT NULL,
    order_number character varying(64) NOT NULL,
    task_type character varying(50) NOT NULL,
    delivery_agent_id uuid,
    status character varying(50) DEFAULT 'PENDING_ASSIGNMENT'::character varying NOT NULL,
    customer_name character varying(150) NOT NULL,
    customer_phone character varying(20) NOT NULL,
    address_text text NOT NULL,
    scheduled_slot_start timestamp without time zone,
    scheduled_slot_end timestamp without time zone,
    actual_completion_time timestamp without time zone,
    cancellation_reason character varying(255),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now()
);


--
-- Name: expenses; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.expenses (
    id uuid NOT NULL,
    amount numeric(12,2) NOT NULL,
    branch_id character varying(50) NOT NULL,
    category character varying(50) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    expense_date date NOT NULL,
    notes text,
    payment_mode character varying(30) NOT NULL,
    recorded_by character varying(100),
    reference_number character varying(100),
    title character varying(200) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    vendor_name character varying(150)
);


--
-- Name: inventory_items; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_items (
    id uuid NOT NULL,
    active boolean NOT NULL,
    category character varying(50) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    default_min_alert_level numeric(10,2) NOT NULL,
    description text,
    name character varying(150) NOT NULL,
    sku character varying(64) NOT NULL,
    unit character varying(30) NOT NULL,
    unit_cost numeric(10,2) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL
);


--
-- Name: inventory_transfers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_transfers (
    id uuid NOT NULL,
    completed_at timestamp(6) with time zone,
    completed_by character varying(100),
    created_at timestamp(6) with time zone NOT NULL,
    initiated_by character varying(100),
    notes text,
    quantity numeric(12,2) NOT NULL,
    source_branch_id character varying(50) NOT NULL,
    status character varying(30) NOT NULL,
    target_branch_id character varying(50) NOT NULL,
    transfer_number character varying(64) NOT NULL,
    item_id uuid NOT NULL
);


--
-- Name: notification_logs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notification_logs (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid,
    order_number character varying(64),
    recipient_phone character varying(20) NOT NULL,
    template_id character varying(100) NOT NULL,
    rendered_message text NOT NULL,
    provider character varying(50) DEFAULT 'META_WHATSAPP'::character varying NOT NULL,
    provider_message_id character varying(150),
    status character varying(50) DEFAULT 'SENT'::character varying NOT NULL,
    error_message text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    retry_count integer NOT NULL
);


--
-- Name: notification_templates; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notification_templates (
    id character varying(100) NOT NULL,
    channel character varying(50) DEFAULT 'WHATSAPP'::character varying NOT NULL,
    whatsapp_template_name character varying(150) NOT NULL,
    language_code character varying(10) DEFAULT 'en'::character varying NOT NULL,
    content_template text NOT NULL,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: order_items; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.order_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    service_id uuid NOT NULL,
    category_name_snapshot character varying(100) NOT NULL,
    item_name_snapshot character varying(150) NOT NULL,
    service_type_snapshot character varying(50) NOT NULL,
    unit_price_snapshot numeric(10,2) NOT NULL,
    quantity integer NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    notes text,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: order_outbox_events; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.order_outbox_events (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    aggregate_type character varying(50) NOT NULL,
    aggregate_id character varying(100) NOT NULL,
    event_type character varying(100) NOT NULL,
    payload_json text NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    retry_count integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    published_at timestamp without time zone
);


--
-- Name: order_status_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.order_status_history (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    previous_status character varying(50),
    new_status character varying(50) NOT NULL,
    remarks text,
    changed_by character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: orders; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.orders (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_number character varying(64) NOT NULL,
    branch_id character varying(50) DEFAULT 'BRANCH-001'::character varying NOT NULL,
    customer_id uuid NOT NULL,
    customer_name character varying(150) NOT NULL,
    customer_phone character varying(20) NOT NULL,
    customer_type character varying(50) NOT NULL,
    order_source character varying(50) NOT NULL,
    current_status character varying(50) DEFAULT 'ORDER_CREATED'::character varying NOT NULL,
    payment_status character varying(50) DEFAULT 'PENDING'::character varying NOT NULL,
    pickup_address_text text,
    drop_address_text text,
    pickup_required boolean DEFAULT false NOT NULL,
    drop_required boolean DEFAULT false NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    discount_amount numeric(12,2) DEFAULT 0.00 NOT NULL,
    tax_amount numeric(12,2) DEFAULT 0.00 NOT NULL,
    delivery_charge numeric(12,2) DEFAULT 0.00 NOT NULL,
    total_amount numeric(12,2) NOT NULL,
    internal_notes text,
    special_instructions text,
    created_by character varying(100) NOT NULL,
    updated_by character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    version bigint DEFAULT 0,
    coupon_code character varying(50)
);


--
-- Name: payment_records; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payment_records (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    order_number character varying(64) NOT NULL,
    amount numeric(12,2) NOT NULL,
    currency character varying(10) DEFAULT 'INR'::character varying NOT NULL,
    provider character varying(50) NOT NULL,
    gateway_order_id character varying(120),
    gateway_payment_link_id character varying(120),
    gateway_payment_link_url text,
    status character varying(50) DEFAULT 'PENDING'::character varying NOT NULL,
    payment_method character varying(50),
    idempotency_key character varying(128) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    version bigint DEFAULT 0
);


--
-- Name: payment_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payment_transactions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    payment_record_id uuid NOT NULL,
    gateway_transaction_id character varying(150),
    raw_webhook_payload text,
    signature_verified boolean DEFAULT false NOT NULL,
    event_timestamp timestamp without time zone DEFAULT now() NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: price_configurations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.price_configurations (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_id character varying(50) NOT NULL,
    service_id uuid NOT NULL,
    base_price numeric(10,2) NOT NULL,
    effective_from timestamp without time zone DEFAULT now() NOT NULL,
    effective_to timestamp without time zone,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.roles (
    roles character varying(50) NOT NULL,
    description character varying(255) NOT NULL,
    id integer NOT NULL
);


--
-- Name: roles_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: roles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.roles_id_seq OWNED BY public.roles.id;


--
-- Name: service_categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.service_categories (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description text,
    display_order integer DEFAULT 0 NOT NULL,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: services; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.services (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    category_id uuid NOT NULL,
    name character varying(150) NOT NULL,
    service_type character varying(100) NOT NULL,
    piece_type character varying(50) DEFAULT 'PIECE'::character varying NOT NULL,
    description text,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now()
);


--
-- Name: stock_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stock_transactions (
    id uuid NOT NULL,
    balance_after numeric(12,2) NOT NULL,
    branch_id character varying(50) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    performed_by character varying(100),
    quantity_change numeric(12,2) NOT NULL,
    reference_number character varying(100),
    remarks text,
    transaction_type character varying(40) NOT NULL,
    item_id uuid NOT NULL
);


--
-- Name: user_roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_roles (
    user_id uuid NOT NULL,
    role_id integer NOT NULL
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_id character varying(50) DEFAULT 'BRANCH-001'::character varying,
    username character varying(100) NOT NULL,
    email character varying(150),
    phone character varying(20) NOT NULL,
    password_hash character varying(255) NOT NULL,
    full_name character varying(150) NOT NULL,
    active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now(),
    version bigint DEFAULT 0
);


--
-- Name: roles id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles ALTER COLUMN id SET DEFAULT nextval('public.roles_id_seq'::regclass);


--
-- Name: branch_stocks branch_stocks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_stocks
    ADD CONSTRAINT branch_stocks_pkey PRIMARY KEY (id);


--
-- Name: branches branches_code_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branches
    ADD CONSTRAINT branches_code_key UNIQUE (code);


--
-- Name: branches branches_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branches
    ADD CONSTRAINT branches_pkey PRIMARY KEY (id);


--
-- Name: coupon_usages coupon_usages_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.coupon_usages
    ADD CONSTRAINT coupon_usages_pkey PRIMARY KEY (id);


--
-- Name: coupons coupons_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.coupons
    ADD CONSTRAINT coupons_pkey PRIMARY KEY (id);


--
-- Name: customer_addresses customer_addresses_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer_addresses
    ADD CONSTRAINT customer_addresses_pkey PRIMARY KEY (id);


--
-- Name: customers customers_phone_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_phone_key UNIQUE (phone);


--
-- Name: customers customers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_pkey PRIMARY KEY (id);


--
-- Name: delivery_agents delivery_agents_phone_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_agents
    ADD CONSTRAINT delivery_agents_phone_key UNIQUE (phone);


--
-- Name: delivery_agents delivery_agents_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_agents
    ADD CONSTRAINT delivery_agents_pkey PRIMARY KEY (id);


--
-- Name: delivery_agents delivery_agents_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_agents
    ADD CONSTRAINT delivery_agents_user_id_key UNIQUE (user_id);


--
-- Name: delivery_task_history delivery_task_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_task_history
    ADD CONSTRAINT delivery_task_history_pkey PRIMARY KEY (id);


--
-- Name: delivery_tasks delivery_tasks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_tasks
    ADD CONSTRAINT delivery_tasks_pkey PRIMARY KEY (id);


--
-- Name: delivery_tasks delivery_tasks_task_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_tasks
    ADD CONSTRAINT delivery_tasks_task_number_key UNIQUE (task_number);


--
-- Name: expenses expenses_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.expenses
    ADD CONSTRAINT expenses_pkey PRIMARY KEY (id);


--
-- Name: inventory_items inventory_items_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_items
    ADD CONSTRAINT inventory_items_pkey PRIMARY KEY (id);


--
-- Name: inventory_transfers inventory_transfers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transfers
    ADD CONSTRAINT inventory_transfers_pkey PRIMARY KEY (id);


--
-- Name: notification_logs notification_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification_logs
    ADD CONSTRAINT notification_logs_pkey PRIMARY KEY (id);


--
-- Name: notification_templates notification_templates_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification_templates
    ADD CONSTRAINT notification_templates_pkey PRIMARY KEY (id);


--
-- Name: order_items order_items_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.order_items
    ADD CONSTRAINT order_items_pkey PRIMARY KEY (id);


--
-- Name: order_outbox_events order_outbox_events_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.order_outbox_events
    ADD CONSTRAINT order_outbox_events_pkey PRIMARY KEY (id);


--
-- Name: order_status_history order_status_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.order_status_history
    ADD CONSTRAINT order_status_history_pkey PRIMARY KEY (id);


--
-- Name: orders orders_order_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.orders
    ADD CONSTRAINT orders_order_number_key UNIQUE (order_number);


--
-- Name: orders orders_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.orders
    ADD CONSTRAINT orders_pkey PRIMARY KEY (id);


--
-- Name: payment_records payment_records_gateway_payment_link_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_records
    ADD CONSTRAINT payment_records_gateway_payment_link_id_key UNIQUE (gateway_payment_link_id);


--
-- Name: payment_records payment_records_idempotency_key_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_records
    ADD CONSTRAINT payment_records_idempotency_key_key UNIQUE (idempotency_key);


--
-- Name: payment_records payment_records_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_records
    ADD CONSTRAINT payment_records_pkey PRIMARY KEY (id);


--
-- Name: payment_transactions payment_transactions_gateway_transaction_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT payment_transactions_gateway_transaction_id_key UNIQUE (gateway_transaction_id);


--
-- Name: payment_transactions payment_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT payment_transactions_pkey PRIMARY KEY (id);


--
-- Name: price_configurations price_configurations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.price_configurations
    ADD CONSTRAINT price_configurations_pkey PRIMARY KEY (id);


--
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- Name: service_categories service_categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.service_categories
    ADD CONSTRAINT service_categories_pkey PRIMARY KEY (id);


--
-- Name: services services_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_pkey PRIMARY KEY (id);


--
-- Name: stock_transactions stock_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stock_transactions
    ADD CONSTRAINT stock_transactions_pkey PRIMARY KEY (id);


--
-- Name: branch_stocks ukeblgbbollawqnp89ow3twkkir; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_stocks
    ADD CONSTRAINT ukeblgbbollawqnp89ow3twkkir UNIQUE (branch_id, item_id);


--
-- Name: coupons ukeplt0kkm9yf2of2lnx6c1oy9b; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.coupons
    ADD CONSTRAINT ukeplt0kkm9yf2of2lnx6c1oy9b UNIQUE (code);


--
-- Name: inventory_transfers ukjs1po0r4st3fwv39h401tp4yg; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transfers
    ADD CONSTRAINT ukjs1po0r4st3fwv39h401tp4yg UNIQUE (transfer_number);


--
-- Name: inventory_items ukp0mih1lkha7t38jh46r3uu0eg; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_items
    ADD CONSTRAINT ukp0mih1lkha7t38jh46r3uu0eg UNIQUE (sku);


--
-- Name: price_configurations uq_price_config_service_branch; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.price_configurations
    ADD CONSTRAINT uq_price_config_service_branch UNIQUE (service_id, branch_id);


--
-- Name: roles uq_roles_roles; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT uq_roles_roles UNIQUE (roles);


--
-- Name: user_roles user_roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_pkey PRIMARY KEY (user_id, role_id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_phone_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_phone_key UNIQUE (phone);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: branches branches_admin_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branches
    ADD CONSTRAINT branches_admin_user_id_fkey FOREIGN KEY (admin_user_id) REFERENCES public.users(id) ON DELETE SET NULL;


--
-- Name: customer_addresses customer_addresses_customer_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer_addresses
    ADD CONSTRAINT customer_addresses_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES public.customers(id) ON DELETE CASCADE;


--
-- Name: delivery_task_history delivery_task_history_task_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_task_history
    ADD CONSTRAINT delivery_task_history_task_id_fkey FOREIGN KEY (task_id) REFERENCES public.delivery_tasks(id) ON DELETE CASCADE;


--
-- Name: delivery_tasks delivery_tasks_delivery_agent_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delivery_tasks
    ADD CONSTRAINT delivery_tasks_delivery_agent_id_fkey FOREIGN KEY (delivery_agent_id) REFERENCES public.delivery_agents(id);


--
-- Name: branch_stocks fk2q3fkyi6rvkb3mnitblgcvstc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.branch_stocks
    ADD CONSTRAINT fk2q3fkyi6rvkb3mnitblgcvstc FOREIGN KEY (item_id) REFERENCES public.inventory_items(id);


--
-- Name: inventory_transfers fkbs4u1xwisjuhkfjr8lsngjopp; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transfers
    ADD CONSTRAINT fkbs4u1xwisjuhkfjr8lsngjopp FOREIGN KEY (item_id) REFERENCES public.inventory_items(id);


--
-- Name: stock_transactions fkbu0o4vmyocuoka0c99p4xp8dy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stock_transactions
    ADD CONSTRAINT fkbu0o4vmyocuoka0c99p4xp8dy FOREIGN KEY (item_id) REFERENCES public.inventory_items(id);


--
-- Name: order_items order_items_order_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.order_items
    ADD CONSTRAINT order_items_order_id_fkey FOREIGN KEY (order_id) REFERENCES public.orders(id) ON DELETE CASCADE;


--
-- Name: order_status_history order_status_history_order_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.order_status_history
    ADD CONSTRAINT order_status_history_order_id_fkey FOREIGN KEY (order_id) REFERENCES public.orders(id) ON DELETE CASCADE;


--
-- Name: payment_transactions payment_transactions_payment_record_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT payment_transactions_payment_record_id_fkey FOREIGN KEY (payment_record_id) REFERENCES public.payment_records(id) ON DELETE CASCADE;


--
-- Name: price_configurations price_configurations_service_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.price_configurations
    ADD CONSTRAINT price_configurations_service_id_fkey FOREIGN KEY (service_id) REFERENCES public.services(id) ON DELETE CASCADE;


--
-- Name: services services_category_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_category_id_fkey FOREIGN KEY (category_id) REFERENCES public.service_categories(id) ON DELETE CASCADE;


--
-- Name: user_roles user_roles_role_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_role_id_fkey FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE CASCADE;


--
-- Name: user_roles user_roles_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

