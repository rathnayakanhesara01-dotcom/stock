-- Insert default users
-- Password for admin is 'admin123', for others is 'password123' (hashed with BCrypt)
INSERT INTO users (username, password_hash, role, created_at, updated_at) VALUES
('admin', '$2a$12$n87hAEjCF7k9WEyzzId50OTMHBSy7PnzqzQ572JnXxa97UN9IhS/W', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYoHPwk/y/o/S6', 'MANAGER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('clerk', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYoHPwk/y/o/S6', 'CLERK', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample customers
INSERT INTO customers (account_number, name, address, phone, units_consumed, created_at, updated_at) VALUES
('PAH202408130001', 'John Smith', '123 Main Street, Springfield, IL 62701', '1234567890', 150.50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('PAH202408130002', 'Sarah Johnson', '456 Oak Avenue, Chicago, IL 60601', '2345678901', 200.75, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('PAH202408130003', 'Michael Brown', '789 Pine Road, Peoria, IL 61602', '3456789012', 125.25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('PAH202408130004', 'Emily Davis', '321 Elm Street, Rockford, IL 61103', '4567890123', 300.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('PAH202408130005', 'David Wilson', '654 Maple Drive, Naperville, IL 60540', '5678901234', 175.80, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample items
INSERT INTO items (name, price, stock_quantity, low_stock_threshold, created_at, updated_at) VALUES
('Textbook - Mathematics', 45.99, 50, 10, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Textbook - Science', 52.50, 35, 10, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Notebook Set', 12.99, 100, 20, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pen Pack (10 pens)', 8.75, 75, 15, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Calculator', 25.00, 25, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Ruler Set', 5.50, 80, 15, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Art Supplies Kit', 35.99, 20, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Backpack', 29.99, 15, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Lab Equipment Set', 89.99, 10, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Sports Equipment', 65.00, 8, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample bills (removed invalid bill_date column)
INSERT INTO bills (customer_id, bill_number, total_amount, status, created_at, updated_at) VALUES
(1, 'BILL-20240813-0001', 58.98, 'PAID', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'BILL-20240813-0002', 87.49, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'BILL-20240812-0001', 33.75, 'PAID', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample bill items
INSERT INTO bill_items (bill_id, item_id, quantity, unit_price, line_total) VALUES
-- Bill 1 items
(1, 1, 1, 45.99, 45.99),
(1, 4, 1, 8.75, 8.75),
(1, 6, 1, 5.50, 5.50),
-- Bill 2 items  
(2, 2, 1, 52.50, 52.50),
(2, 3, 2, 12.99, 25.98),
(2, 4, 1, 8.75, 8.75),
-- Bill 3 items
(3, 5, 1, 25.00, 25.00),
(3, 4, 1, 8.75, 8.75);
-- User added via signup on 2025-08-21 09:32:30
INSERT INTO users (username, password_hash, role, created_at, updated_at) VALUES
('test', '$2a$12$4/zeBHCF9bg3Vr.jAXylA.T/wI82guxomMJHn1bYMv48x91wXW36q', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
