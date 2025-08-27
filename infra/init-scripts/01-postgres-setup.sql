-- PostgreSQL initialization script for Account and Payment services

-- Create separate databases for each service
CREATE DATABASE eshop_accounts;
CREATE DATABASE eshop_payments;

-- Grant permissions to eshop user
GRANT ALL PRIVILEGES ON DATABASE eshop_accounts TO eshop;
GRANT ALL PRIVILEGES ON DATABASE eshop_payments TO eshop;

-- Connect to accounts database and create tables
\c eshop_accounts;

-- Users table for account-service
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    shipping_address JSONB,
    billing_address JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index on email for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Connect to payments database and create tables  
\c eshop_payments;

-- Payments table for payment-service
CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID UNIQUE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(64) UNIQUE NOT NULL,
    payment_method VARCHAR(50),
    gateway_reference VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_payments_order_id ON payments(order_id);
CREATE INDEX IF NOT EXISTS idx_payments_idempotency_key ON payments(idempotency_key);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);

-- Add constraint for status values
ALTER TABLE payments ADD CONSTRAINT chk_payment_status 
CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED'));

-- Insert some test data
\c eshop_accounts;
INSERT INTO users (email, password_hash, full_name, shipping_address, billing_address) 
VALUES (
    'test@example.com',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- password: 'password'
    'Test User',
    '{"street": "123 Main St", "city": "Anytown", "state": "CA", "zip": "12345"}',
    '{"street": "123 Main St", "city": "Anytown", "state": "CA", "zip": "12345"}'
) ON CONFLICT (email) DO NOTHING;