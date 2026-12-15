-- =====================================================
--  Grocery Store Billing System - Database Script
--  Database : MySQL 8.0
-- =====================================================

DROP DATABASE IF EXISTS grocery_db;
CREATE DATABASE grocery_db;
USE grocery_db;

-- 1. Users (Admin / Cashier)
CREATE TABLE users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    CHAR(64)     NOT NULL,          -- SHA-256 hash
    full_name   VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN','CASHIER') NOT NULL DEFAULT 'CASHIER'
);

-- 2. Products
CREATE TABLE products (
    product_id  INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    category    VARCHAR(50)   NOT NULL,
    price       DECIMAL(10,2) NOT NULL CHECK (price > 0),
    gst_rate    DECIMAL(5,2)  NOT NULL DEFAULT 0,
    stock_qty   INT           NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    unit        VARCHAR(20)   NOT NULL
);

-- 3. Bills (one row per customer bill)
CREATE TABLE bills (
    bill_id        INT AUTO_INCREMENT PRIMARY KEY,
    bill_date      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    customer_name  VARCHAR(100),
    customer_phone VARCHAR(15),
    subtotal       DECIMAL(10,2) NOT NULL,
    gst_amount     DECIMAL(10,2) NOT NULL,
    discount       DECIMAL(10,2) NOT NULL DEFAULT 0,
    grand_total    DECIMAL(10,2) NOT NULL,
    cashier_id     INT NOT NULL,
    FOREIGN KEY (cashier_id) REFERENCES users(user_id)
);

-- 4. Bill items (products inside each bill)
CREATE TABLE bill_items (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    bill_id     INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL CHECK (quantity > 0),
    unit_price  DECIMAL(10,2) NOT NULL,
    gst_rate    DECIMAL(5,2)  NOT NULL,
    amount      DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (bill_id)    REFERENCES bills(bill_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Default users  (password: admin123 / cash123)
INSERT INTO users (username, password, full_name, role) VALUES
('admin',   SHA2('admin123', 256), 'Rupan Kumar Yadav', 'ADMIN'),
('cashier', SHA2('cash123', 256),  'Counter Cashier',   'CASHIER');

-- Sample products
INSERT INTO products (name, category, price, gst_rate, stock_qty, unit) VALUES
('Wheat Flour (Atta) 5 kg',   'Staples',        245.00,  0, 40, 'Bag'),
('Basmati Rice 1 kg',         'Staples',        120.00,  5, 60, 'Pack'),
('Toor Dal 1 kg',             'Pulses',         165.00,  0, 35, 'Pack'),
('Chana Dal 1 kg',            'Pulses',          98.00,  0, 30, 'Pack'),
('Besan 500 g',               'Staples',         62.00,  5, 25, 'Pack'),
('Sugar 1 kg',                'Staples',         46.00,  5, 80, 'Pack'),
('Iodised Salt 1 kg',         'Staples',         28.00,  0, 70, 'Pack'),
('Mustard Oil 1 L',           'Oil & Ghee',     175.00,  5, 30, 'Bottle'),
('Desi Ghee 500 ml',          'Oil & Ghee',     340.00, 12, 15, 'Jar'),
('Tea Powder 250 g',          'Beverages',      135.00,  5, 40, 'Pack'),
('Turmeric Powder 200 g',     'Spices',          58.00,  5, 45, 'Pack'),
('Red Chilli Powder 200 g',   'Spices',          72.00,  5, 40, 'Pack'),
('Poha 500 g',                'Staples',         38.00,  0, 30, 'Pack'),
('Instant Noodles (Pack of 4)','Snacks',          56.00, 12, 50, 'Pack'),
('Glucose Biscuits 250 g',    'Snacks',          30.00, 18, 60, 'Pack'),
('Milk 1 L',                  'Dairy',           62.00,  0, 25, 'Packet'),
('Paneer 200 g',              'Dairy',           90.00,  5,  8, 'Pack'),
('Curd 400 g',                'Dairy',           45.00,  5,  6, 'Cup'),
('Bath Soap 100 g',           'Personal Care',   38.00, 18, 90, 'Piece'),
('Toothpaste 150 g',          'Personal Care',   95.00, 18, 35, 'Tube'),
('Detergent Powder 1 kg',     'Household',      110.00, 18, 28, 'Pack'),
('Onion 1 kg',                'Vegetables',      40.00,  0,  4, 'Kg'),
('Potato 1 kg',               'Vegetables',      30.00,  0, 50, 'Kg');
