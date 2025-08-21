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