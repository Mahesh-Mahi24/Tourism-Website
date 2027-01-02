CREATE TABLE app_users (
 id UUID PRIMARY KEY, full_name VARCHAR(120) NOT NULL, email VARCHAR(254) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
 enabled BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE travel_products (
 id UUID PRIMARY KEY, name VARCHAR(180) NOT NULL, description VARCHAR(4000) NOT NULL,
 type VARCHAR(32) NOT NULL, supplier_name VARCHAR(180), unit_price NUMERIC(12,2) NOT NULL CHECK(unit_price > 0),
 currency VARCHAR(3) NOT NULL DEFAULT 'INR', available_units INTEGER NOT NULL CHECK(available_units >= 0),
 active BOOLEAN NOT NULL DEFAULT TRUE, version BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE bookings (
 id UUID PRIMARY KEY, booking_reference VARCHAR(24) NOT NULL UNIQUE, customer_id UUID NOT NULL REFERENCES app_users(id),
 product_id UUID NOT NULL REFERENCES travel_products(id), quantity INTEGER NOT NULL CHECK(quantity BETWEEN 1 AND 12),
 travel_date DATE NOT NULL, total_amount NUMERIC(12,2) NOT NULL, currency VARCHAR(3) NOT NULL,
 status VARCHAR(24) NOT NULL, fulfilment_status VARCHAR(40) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(), version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_bookings_customer ON bookings(customer_id);
CREATE INDEX idx_bookings_status ON bookings(status);
CREATE TABLE payment_records (
 id UUID PRIMARY KEY, booking_id UUID NOT NULL UNIQUE REFERENCES bookings(id), razorpay_order_id VARCHAR(80) NOT NULL UNIQUE,
 razorpay_payment_id VARCHAR(80) UNIQUE, amount NUMERIC(12,2) NOT NULL, currency VARCHAR(3) NOT NULL,
 status VARCHAR(24) NOT NULL, last_webhook_event_id VARCHAR(120), created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE processed_webhook_events (
 event_id VARCHAR(120) PRIMARY KEY,
 processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
