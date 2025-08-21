-- =============================================================================
-- ESQUEMA DE BASE DE DATOS CONSOLIDADO - SISTEMA BANCARIO DEVSU
-- =============================================================================
--
-- ⚠️  IMPORTANTE: NO EJECUTAR ESTOS SCRIPTS MANUALMENTE
--
-- Este archivo es solo para REVISIÓN. Los scripts se ejecutan automáticamente 
-- mediante Flyway durante el inicio de los microservicios.
--
-- Estructura:
-- 1. MS-CLIENTS Database (ms_clients_db)
--    - persons: Información personal
--    - clients: Información de clientes
-- 
-- 2. MS-ACCOUNTS Database (ms_accounts_db)
--    - accounts: Cuentas bancarias
--    - transactions: Transacciones financieras
--
-- =============================================================================

-- =============================================================================
-- MS-CLIENTS DATABASE (ms_clients_db)
-- =============================================================================

-- -----------------------------------------------------------------------------
-- V1: TABLA PERSONS
-- -----------------------------------------------------------------------------
-- Create persons table
CREATE TABLE persons (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(50) NOT NULL,
    age INTEGER NOT NULL,
    identification VARCHAR(100) NOT NULL UNIQUE,
    address VARCHAR(500) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for better performance on identification searches
CREATE INDEX idx_persons_identification ON persons(identification);

-- Create index for better performance on name searches
CREATE INDEX idx_persons_name ON persons(name);

-- -----------------------------------------------------------------------------
-- V2: TABLA CLIENTS
-- -----------------------------------------------------------------------------
-- Create clients table
CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    client_id VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL DEFAULT true,
    active_accounts INTEGER NOT NULL DEFAULT 0,
    person_id BIGINT NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraint to persons table
    CONSTRAINT fk_clients_person_id 
        FOREIGN KEY (person_id) 
        REFERENCES persons(id) 
        ON DELETE CASCADE
);

-- Create index for better performance on client_id searches (used as username)
CREATE INDEX idx_clients_client_id ON clients(client_id);

-- Create index for better performance on person_id searches
CREATE INDEX idx_clients_person_id ON clients(person_id);

-- Create index for better performance on status searches
CREATE INDEX idx_clients_status ON clients(status);

-- Create index for better performance on active_accounts searches
CREATE INDEX idx_clients_active_accounts ON clients(active_accounts);

-- Add comment to explain the relationship
COMMENT ON TABLE clients IS 'Client accounts with one-to-one relationship to persons';
COMMENT ON COLUMN clients.client_id IS 'Unique identifier used as username for authentication';
COMMENT ON COLUMN clients.active_accounts IS 'Number of active accounts for this client';
COMMENT ON COLUMN clients.person_id IS 'One-to-one relationship with persons table';

-- -----------------------------------------------------------------------------
-- V3: DATOS DE EJEMPLO PARA MS-CLIENTS
-- -----------------------------------------------------------------------------
-- Insert sample persons
INSERT INTO persons (name, gender, age, identification, address, phone) VALUES
('Juan Pérez García', 'Male', 30, '12345678', 'Calle 123 #45-67, Bogotá', '555-1234'),
('María González López', 'Female', 25, '87654321', 'Avenida 456 #78-90, Medellín', '555-5678'),
('Carlos Rodríguez Silva', 'Male', 35, '11223344', 'Carrera 15 #25-30, Cali', '555-9999');

-- Insert sample clients
INSERT INTO clients (client_id, password, status, active_accounts, person_id) VALUES
('juan.perez', 'SecurePass123@', true, 1, 1),
('maria.gonzalez', 'MyPassword456#', true, 1, 2),
('carlos.rodriguez', 'StrongPass789!', true, 0, 3);

-- =============================================================================
-- MS-ACCOUNTS DATABASE (ms_accounts_db)
-- =============================================================================

-- -----------------------------------------------------------------------------
-- V1: TABLA ACCOUNTS
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- V2: TABLA TRANSACTIONS
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- V3: DATOS DE EJEMPLO PARA MS-ACCOUNTS
-- -----------------------------------------------------------------------------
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

-- =============================================================================
-- FIN DEL ESQUEMA
-- =============================================================================
-- 
-- RESUMEN:
-- - 4 tablas principales: persons, clients, accounts, transactions
-- - Relaciones: persons ← clients | accounts ← transactions
-- - Índices optimizados para búsquedas frecuentes
-- - Datos de ejemplo para pruebas
--
-- ⚠️  RECUERDA: Estos scripts se ejecutan automáticamente con Flyway
--
-- =============================================================================
