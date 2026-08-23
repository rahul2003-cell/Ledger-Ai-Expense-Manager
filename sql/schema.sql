-- =====================================================================
-- AI Expense & Invoice Manager - Database Schema (MySQL 8)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS expense_ai;
USE expense_ai;

CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor VARCHAR(150) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description VARCHAR(500),
    expense_date DATE NOT NULL,
    ai_categorized BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Seed data so the dashboard and chat have something to show immediately
INSERT INTO expenses (vendor, amount, category, description, expense_date, ai_categorized) VALUES
('Delta Airlines', 412.50, 'Travel', 'Flight to client site', '2026-07-03', TRUE),
('Marriott Hotels', 289.00, 'Travel', 'Conference hotel stay', '2026-07-04', TRUE),
('Amazon Web Services', 156.32, 'Software', 'Monthly cloud hosting', '2026-07-05', TRUE),
('Starbucks', 18.75, 'Meals', 'Client coffee meeting', '2026-07-08', TRUE),
('Office Depot', 64.20, 'Supplies', 'Notebooks and pens', '2026-07-10', TRUE),
('Uber', 32.40, 'Travel', 'Airport transfer', '2026-07-11', TRUE),
('Slack', 12.50, 'Software', 'Team workspace subscription', '2026-07-12', TRUE),
('The Capital Grille', 96.80, 'Meals', 'Team dinner', '2026-07-15', TRUE),
('Delta Airlines', 388.00, 'Travel', 'Return flight', '2026-07-18', TRUE),
('Adobe', 54.99, 'Software', 'Creative Cloud subscription', '2026-07-20', TRUE);
