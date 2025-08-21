-- Create transactions table
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    transaction_type VARCHAR(10) NOT NULL CHECK (transaction_type IN ('INCOME', 'EGRESS')),
    amount DECIMAL(15,2) NOT NULL,
    description VARCHAR(500),
    balance DECIMAL(15,2) NOT NULL,
    account_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraint to accounts table
    CONSTRAINT fk_transactions_account_id 
        FOREIGN KEY (account_id) 
        REFERENCES accounts(id) 
        ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_transaction_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_transaction_type ON transactions(transaction_type);
CREATE INDEX idx_transactions_account_date ON transactions(account_id, transaction_date DESC);

-- Add comments to explain the table structure
COMMENT ON TABLE transactions IS 'Financial transactions for bank accounts';
COMMENT ON COLUMN transactions.transaction_date IS 'Date and time when the transaction occurred';
COMMENT ON COLUMN transactions.transaction_type IS 'INCOME (deposit) or EGRESS (withdrawal)';
COMMENT ON COLUMN transactions.amount IS 'Transaction amount (always positive)';
COMMENT ON COLUMN transactions.description IS 'Description of the transaction (transfer, payment, purchase, etc.)';
COMMENT ON COLUMN transactions.balance IS 'Account balance after this transaction';
COMMENT ON COLUMN transactions.account_id IS 'Reference to the account involved in the transaction';
