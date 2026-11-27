-- ============================================
-- Food Donation Platform - Database Schema
-- H2 Embedded Database
-- ============================================

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    full_name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'DONOR',
    organization_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);

-- Food Donations Table
CREATE TABLE IF NOT EXISTS food_donations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    food_name VARCHAR(100) NOT NULL,
    category VARCHAR(30) NOT NULL,
    quantity INT NOT NULL,
    unit VARCHAR(20) NOT NULL DEFAULT 'KG',
    description VARCHAR(500),
    expiry_date DATE,
    pickup_address VARCHAR(255) NOT NULL,
    pickup_time VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (donor_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Donation Requests Table
CREATE TABLE IF NOT EXISTS donation_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL,
    recipient_id INT NOT NULL,
    message VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    FOREIGN KEY (donation_id) REFERENCES food_donations(id) ON DELETE CASCADE,
    FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================
-- Default Admin Account (password: admin123)
-- ============================================
INSERT INTO users (username, password, email, phone, full_name, address, role, active)
SELECT 'admin', 'admin123', 'admin@fooddonation.com', '9999999999',
       'System Administrator', 'Platform HQ', 'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Sample Donor
INSERT INTO users (username, password, email, phone, full_name, address, role, organization_name, active)
SELECT 'donor1', 'donor123', 'donor@example.com', '9876543210',
       'Ravi Kumar', '123 MG Road, Delhi', 'DONOR', 'Kumar Restaurant', TRUE
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'donor1');

-- Sample Recipient
INSERT INTO users (username, password, email, phone, full_name, address, role, organization_name, active)
SELECT 'ngo1', 'ngo123', 'ngo@example.com', '9123456789',
       'Priya Sharma', '456 Nehru Nagar, Delhi', 'RECIPIENT', 'Helping Hands NGO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'ngo1');
