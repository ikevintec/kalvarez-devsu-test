-- Create accounts table
CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('SAVINGS', 'CHECKING')),
    initial_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    current_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status BOOLEAN NOT NULL DEFAULT true,
    client_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_accounts_account_number ON accounts(account_number);
CREATE INDEX idx_accounts_client_id ON accounts(client_id);
CREATE INDEX idx_accounts_status ON accounts(status);
CREATE INDEX idx_accounts_account_type ON accounts(account_type);

-- Add comments to explain the table structure
COMMENT ON TABLE accounts IS 'Bank accounts belonging to clients from other microservices';
COMMENT ON COLUMN accounts.account_number IS 'Unique account identifier';
COMMENT ON COLUMN accounts.account_type IS 'Type of account: SAVINGS or CHECKING';
COMMENT ON COLUMN accounts.initial_balance IS 'Account balance when created';
COMMENT ON COLUMN accounts.current_balance IS 'Current account balance updated by transactions';
COMMENT ON COLUMN accounts.client_id IS 'Reference to client from another microservice';
