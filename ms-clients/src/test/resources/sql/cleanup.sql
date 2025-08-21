-- Script for cleaning test data before each integration test
-- This script truncates all tables and resets sequences to ensure clean state

-- Truncate tables in correct order (respecting foreign key constraints)
TRUNCATE TABLE clients RESTART IDENTITY CASCADE;
TRUNCATE TABLE persons RESTART IDENTITY CASCADE;

-- Reset sequences to start from 1 (optional, RESTART IDENTITY already does this)
-- ALTER SEQUENCE persons_id_seq RESTART WITH 1;
-- ALTER SEQUENCE clients_id_seq RESTART WITH 1;
