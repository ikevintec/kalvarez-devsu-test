-- Insert sample accounts (only 2 accounts)
INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, client_id) VALUES
('ACC-001-SAVINGS', 'SAVINGS', 1000.00, 1000.00, true, 1),    -- Account without movements
('ACC-002-CHECKING', 'CHECKING', 500.00, 750.00, true, 2);     -- Account with movements

-- Insert sample transactions (only for account 2)
INSERT INTO transactions (transaction_date, transaction_type, amount, description, balance, account_id) VALUES
-- Transactions for account 2 (ACC-002-CHECKING) - Balance progression: 500.00 → 800.00 → 650.00 → 750.00
(CURRENT_TIMESTAMP - INTERVAL '5 days', 'INCOME', 300.00, 'Salary deposit from employer', 800.00, 2),
(CURRENT_TIMESTAMP - INTERVAL '3 days', 'EGRESS', -150.00, 'Utility bill payment', 650.00, 2),
(CURRENT_TIMESTAMP - INTERVAL '1 day', 'INCOME', 100.00, 'Freelance payment received', 750.00, 2);
