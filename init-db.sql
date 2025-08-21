-- Crear la base de datos para MS-Clients
CREATE DATABASE ms_clients_db;

-- Crear la base de datos para MS-Accounts  
CREATE DATABASE ms_accounts_db;

-- Grant permissions para el usuario root
GRANT ALL PRIVILEGES ON DATABASE ms_clients_db TO root;
GRANT ALL PRIVILEGES ON DATABASE ms_accounts_db TO root;

-- Crear extensiones necesarias en ambas bases de datos
\c ms_clients_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

\c ms_accounts_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
