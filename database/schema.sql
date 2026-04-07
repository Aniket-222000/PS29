-- Lightweight CRM Database Schema
-- MySQL 8.x

CREATE DATABASE IF NOT EXISTS crm_db;
USE crm_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'SALESPERSON') NOT NULL DEFAULT 'SALESPERSON',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Pipeline stages
CREATE TABLE IF NOT EXISTS pipeline_stages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    color VARCHAR(7) DEFAULT '#6366f1',
    description VARCHAR(255)
);

-- Contacts
CREATE TABLE IF NOT EXISTS contacts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    company VARCHAR(100),
    address TEXT,
    notes TEXT,
    owner_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Deals
CREATE TABLE IF NOT EXISTS deals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    value DECIMAL(15,2) DEFAULT 0.00,
    contact_id BIGINT,
    stage_id BIGINT,
    owner_id BIGINT,
    expected_close_date DATE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE SET NULL,
    FOREIGN KEY (stage_id) REFERENCES pipeline_stages(id) ON DELETE SET NULL,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Deal history
CREATE TABLE IF NOT EXISTS deal_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    deal_id BIGINT NOT NULL,
    from_stage_id BIGINT,
    to_stage_id BIGINT,
    changed_by_id BIGINT,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (deal_id) REFERENCES deals(id) ON DELETE CASCADE,
    FOREIGN KEY (from_stage_id) REFERENCES pipeline_stages(id) ON DELETE SET NULL,
    FOREIGN KEY (to_stage_id) REFERENCES pipeline_stages(id) ON DELETE SET NULL,
    FOREIGN KEY (changed_by_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Activities
CREATE TABLE IF NOT EXISTS activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type ENUM('CALL', 'MEETING', 'EMAIL', 'NOTE') NOT NULL,
    subject VARCHAR(200) NOT NULL,
    description TEXT,
    contact_id BIGINT,
    deal_id BIGINT,
    performed_by_id BIGINT,
    activity_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE CASCADE,
    FOREIGN KEY (deal_id) REFERENCES deals(id) ON DELETE SET NULL,
    FOREIGN KEY (performed_by_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Reminders
CREATE TABLE IF NOT EXISTS reminders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    due_date_time TIMESTAMP NOT NULL,
    type ENUM('CALL', 'FOLLOW_UP', 'MEETING', 'EMAIL', 'OTHER') NOT NULL DEFAULT 'OTHER',
    status ENUM('PENDING', 'DONE', 'DISMISSED') NOT NULL DEFAULT 'PENDING',
    user_id BIGINT NOT NULL,
    deal_id BIGINT,
    contact_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (deal_id) REFERENCES deals(id) ON DELETE SET NULL,
    FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE SET NULL
);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(500) NOT NULL,
    type VARCHAR(50) DEFAULT 'INFO',
    user_id BIGINT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Default pipeline stages
INSERT INTO pipeline_stages (name, display_order, color, description) VALUES
('Lead', 1, '#8b5cf6', 'New lead or prospect'),
('Qualified', 2, '#6366f1', 'Lead has been qualified'),
('Proposal', 3, '#3b82f6', 'Proposal sent to prospect'),
('Negotiation', 4, '#f59e0b', 'In negotiation phase'),
('Closed Won', 5, '#10b981', 'Deal successfully closed'),
('Closed Lost', 6, '#ef4444', 'Deal was lost')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- Dummy User (Password is 'admin123')
INSERT INTO users (id, username, email, password, full_name, role) VALUES
(1, 'admin', 'admin@crm.com', '$2a$10$vI8aWNnToomx2T8J.C.o3edVz20w3nC62fQ9D.0uT5wIhhR9s1O3G', 'System Admin', 'ADMIN')
ON DUPLICATE KEY UPDATE username=VALUES(username);

-- Dummy Contacts
INSERT INTO contacts (id, first_name, last_name, email, phone, company, owner_id) VALUES
(1, 'John', 'Doe', 'john.doe@example.com', '555-0101', 'Tech Corp', 1),
(2, 'Jane', 'Smith', 'jane.smith@example.com', '555-0102', 'Design Studio', 1),
(3, 'Michael', 'Johnson', 'mj@example.com', '555-0103', 'Global Logistics', 1)
ON DUPLICATE KEY UPDATE email=VALUES(email);

-- Dummy Deals
INSERT INTO deals (id, title, value, contact_id, stage_id, owner_id, expected_close_date) VALUES
(1, 'Website Redesign', 15000.00, 2, 2, 1, DATE_ADD(CURRENT_DATE(), INTERVAL 15 DAY)), -- stage 2 is Qualified
(2, 'Enterprise License', 45000.00, 3, 1, 1, DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY)), -- stage 1 is Lead
(3, 'Consulting Retainer', 8000.00, 1, 5, 1, DATE_SUB(CURRENT_DATE(), INTERVAL 5 DAY))   -- stage 5 is Closed Won
ON DUPLICATE KEY UPDATE title=VALUES(title);

-- Dummy Activities
INSERT INTO activities (type, subject, description, contact_id, deal_id, performed_by_id, activity_date) VALUES
('CALL', 'Discovery Call', 'Discussed their pain points.', 3, 2, 1, DATE_SUB(CURRENT_TIMESTAMP(), INTERVAL 2 DAY)),
('MEETING', 'Project Kickoff', 'Met with Jane to review timeline.', 2, 1, 1, DATE_SUB(CURRENT_TIMESTAMP(), INTERVAL 4 HOUR));

-- Dummy Reminders (One Pending future, one Pending overdue)
INSERT INTO reminders (title, description, due_date_time, type, status, user_id, contact_id, deal_id) VALUES
('Follow up on license', 'Call Michael regarding the enterprise tier.', DATE_ADD(CURRENT_TIMESTAMP(), INTERVAL 2 HOUR), 'FOLLOW_UP', 'PENDING', 1, 3, 2),
('Send contract to John', 'Remember to send the final MSA.', DATE_SUB(CURRENT_TIMESTAMP(), INTERVAL 1 DAY), 'EMAIL', 'PENDING', 1, 1, 3);
