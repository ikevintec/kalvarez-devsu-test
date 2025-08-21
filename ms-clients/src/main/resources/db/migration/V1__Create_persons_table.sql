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
