-- Smart Agriculture Management System Database
CREATE DATABASE IF NOT EXISTS smart_agriculture;
USE smart_agriculture;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('admin', 'farmer') DEFAULT 'farmer',
    full_name VARCHAR(100),
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crops Table
CREATE TABLE IF NOT EXISTS crops (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_name VARCHAR(100) NOT NULL,
    season VARCHAR(50),
    fertilizer_used VARCHAR(100),
    water_requirement VARCHAR(50),
    expected_yield VARCHAR(50),
    farmer_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (farmer_id) REFERENCES users(id)
);

-- Fertilizers Table
CREATE TABLE IF NOT EXISTS fertilizers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_type VARCHAR(100),
    fertilizer_name VARCHAR(100),
    type ENUM('organic', 'chemical'),
    quantity_recommendation VARCHAR(100),
    price_per_kg DECIMAL(10,2)
);

-- Market Prices Table
CREATE TABLE IF NOT EXISTS market_prices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_name VARCHAR(100),
    current_price DECIMAL(10,2),
    demand_status ENUM('High', 'Medium', 'Low'),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Equipment Table
CREATE TABLE IF NOT EXISTS equipment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(100),
    type VARCHAR(50),
    availability ENUM('Available', 'Rented', 'Maintenance') DEFAULT 'Available',
    rental_price_per_day DECIMAL(10,2),
    owner_id INT,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- Reports Table
CREATE TABLE IF NOT EXISTS reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    farmer_id INT,
    total_crops INT,
    total_production VARCHAR(100),
    estimated_profit DECIMAL(10,2),
    report_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (farmer_id) REFERENCES users(id)
);

-- Default Admin User (password: admin123)
INSERT IGNORE INTO users (username, password, role, full_name, phone)
VALUES ('admin', 'admin123', 'admin', 'System Administrator', '9999999999');

-- Sample Fertilizer Data
INSERT IGNORE INTO fertilizers (crop_type, fertilizer_name, type, quantity_recommendation, price_per_kg) VALUES
('Wheat', 'Urea', 'chemical', '50 kg/acre', 18.50),
('Wheat', 'Compost', 'organic', '2 tons/acre', 5.00),
('Rice', 'DAP', 'chemical', '40 kg/acre', 25.00),
('Rice', 'Vermicompost', 'organic', '1.5 tons/acre', 8.00),
('Maize', 'NPK 10-26-26', 'chemical', '60 kg/acre', 22.00),
('Maize', 'Green Manure', 'organic', '1 ton/acre', 3.50),
('Cotton', 'Potash', 'chemical', '30 kg/acre', 20.00),
('Cotton', 'Neem Cake', 'organic', '200 kg/acre', 12.00),
('Tomato', 'Calcium Nitrate', 'chemical', '25 kg/acre', 30.00),
('Tomato', 'Bone Meal', 'organic', '100 kg/acre', 15.00);

-- Sample Market Prices
INSERT IGNORE INTO market_prices (crop_name, current_price, demand_status) VALUES
('Wheat', 2150.00, 'High'),
('Rice', 1950.00, 'High'),
('Maize', 1800.00, 'Medium'),
('Cotton', 6500.00, 'High'),
('Tomato', 1200.00, 'Medium'),
('Potato', 900.00, 'Low'),
('Onion', 1500.00, 'High'),
('Soybean', 3800.00, 'Medium'),
('Sugarcane', 350.00, 'Medium'),
('Mustard', 5200.00, 'High');

-- Sample Equipment
INSERT IGNORE INTO equipment (equipment_name, type, availability, rental_price_per_day) VALUES
('Tractor', 'Heavy Machinery', 'Available', 1500.00),
('Rotavator', 'Tillage', 'Available', 800.00),
('Seed Drill', 'Sowing', 'Available', 600.00),
('Sprayer Pump', 'Irrigation', 'Available', 300.00),
('Harvester', 'Harvesting', 'Rented', 2500.00),
('Plough', 'Tillage', 'Available', 400.00),
('Water Pump', 'Irrigation', 'Available', 250.00),
('Thresher', 'Post-Harvest', 'Available', 700.00);
