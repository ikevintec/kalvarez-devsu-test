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
