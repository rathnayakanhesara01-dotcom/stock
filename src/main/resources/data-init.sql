-- Clear existing data
DELETE FROM bill_items;
DELETE FROM bills;
DELETE FROM customers;
DELETE FROM items;
DELETE FROM users;

-- Insert admin users with known working BCrypt hashes
-- Password for 'admin' is 'admin' 
-- Password for 'admin1' is '123456'
INSERT INTO users (username, password_hash, role, created_at, updated_at) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('admin1', '$2a$10$e0MYzXyjpJS7Pd2AWFdMh.HRuiRgJOgXqOVYxnv.YOYqOJKhQNJHi', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert a simple test customer
INSERT INTO customers (account_number, name, address, phone, units_consumed, created_at, updated_at) VALUES
('TEST001', 'Test Customer', '123 Test Street', '1234567890', 100.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);