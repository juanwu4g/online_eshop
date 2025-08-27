-- Cassandra initialization script for Order service

-- Create keyspace for orders
CREATE KEYSPACE IF NOT EXISTS eshop_orders
WITH REPLICATION = {
    'class': 'SimpleStrategy',
    'replication_factor': 1
};

-- Use the keyspace
USE eshop_orders;

-- Create orders table with primary key optimized for queries
CREATE TABLE IF NOT EXISTS orders_by_id (
    order_id UUID PRIMARY KEY,
    user_id UUID,
    item_id TEXT,
    item_name TEXT,
    qty INT,
    unit_price DECIMAL,
    total_amount DECIMAL,
    status TEXT,
    payment_method TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Create table for querying orders by user (for user's order history)
CREATE TABLE IF NOT EXISTS orders_by_user (
    user_id UUID,
    order_id UUID,
    item_id TEXT,
    item_name TEXT,
    qty INT,
    unit_price DECIMAL,
    total_amount DECIMAL,
    status TEXT,
    payment_method TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (user_id, created_at, order_id)
) WITH CLUSTERING ORDER BY (created_at DESC, order_id ASC);

-- Create table for querying orders by status (for admin/monitoring)
CREATE TABLE IF NOT EXISTS orders_by_status (
    status TEXT,
    created_at TIMESTAMP,
    order_id UUID,
    user_id UUID,
    item_id TEXT,
    item_name TEXT,
    qty INT,
    unit_price DECIMAL,
    total_amount DECIMAL,
    payment_method TEXT,
    updated_at TIMESTAMP,
    PRIMARY KEY (status, created_at, order_id)
) WITH CLUSTERING ORDER BY (created_at DESC, order_id ASC);

-- Insert some sample orders for testing
INSERT INTO orders_by_id (
    order_id, user_id, item_id, item_name, qty, unit_price, total_amount, 
    status, payment_method, created_at, updated_at
) VALUES (
    uuid(), uuid(), '194253818007', 'Apple iPhone 15', 1, 999.00, 999.00,
    'CREATED', 'CREDIT_CARD', toTimestamp(now()), toTimestamp(now())
);

INSERT INTO orders_by_id (
    order_id, user_id, item_id, item_name, qty, unit_price, total_amount, 
    status, payment_method, created_at, updated_at
) VALUES (
    uuid(), uuid(), '887276782508', 'Samsung Galaxy S24', 1, 899.00, 899.00,
    'PAID', 'CREDIT_CARD', toTimestamp(now()), toTimestamp(now())
);

-- Note: In a real application, you would also insert into the other tables
-- for denormalized data. For simplicity, we're just showing the main table here.