-- Pahana Bill System Database Setup Script
-- Run this script in MySQL Workbench to create the database and tables

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS pahana_bill;
USE pahana_bill;

-- Drop existing tables if they exist (for clean setup)
DROP TABLE IF EXISTS user_profiles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS publishers;
DROP TABLE IF EXISTS customers;

-- Create User Roles table (1NF - Atomic values)
CREATE TABLE user_roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) UNIQUE NOT NULL,
    role_description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Users table (2NF - No partial dependencies)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role_id INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES user_roles(role_id),
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role_id (role_id)
);

-- Create User Profiles table (3NF - No transitive dependencies)
CREATE TABLE user_profiles (
    profile_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
);

-- Create Categories table (1NF)
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_name (category_name)
);

-- Create Publishers table (1NF)
CREATE TABLE publishers (
    publisher_id INT AUTO_INCREMENT PRIMARY KEY,
    publisher_name VARCHAR(100) UNIQUE NOT NULL,
    contact_email VARCHAR(100),
    contact_phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_publisher_name (publisher_name)
);

-- Create Books table (2NF - No partial dependencies)
CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    category_id INT NOT NULL,
    publisher VARCHAR(255),
    publication_year INT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT DEFAULT 0,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category_id (category_id),
    INDEX idx_price (price)
);

-- Create Customers table (1NF)
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_name (first_name, last_name)
);

-- Insert sample data

-- Insert user roles
INSERT INTO user_roles (role_name, role_description) VALUES
('admin', 'Administrator with full system access'),
('user', 'Regular user with limited access');

-- Insert sample categories
INSERT INTO categories (category_name, description) VALUES
('Fiction', 'Fictional literature and novels'),
('Non-Fiction', 'Non-fictional books and educational material'),
('Science Fiction', 'Science fiction and fantasy books'),
('Business', 'Business and management books'),
('Technology', 'Technology and programming books'),
('History', 'Historical books and biographies'),
('Children', 'Children books and educational material'),
('Academic', 'Academic and textbook material');

-- Insert sample publishers
INSERT INTO publishers (publisher_name, contact_email, contact_phone, address) VALUES
('Penguin Random House', 'contact@penguin.com', '+1-555-0101', 'New York, NY'),
('HarperCollins', 'info@harpercollins.com', '+1-555-0102', 'New York, NY'),
('Simon & Schuster', 'contact@simonandschuster.com', '+1-555-0103', 'New York, NY'),
('Macmillan Publishers', 'info@macmillan.com', '+1-555-0104', 'London, UK'),
('Hachette Book Group', 'contact@hachette.com', '+1-555-0105', 'New York, NY');

-- Insert sample books
INSERT INTO books (isbn, title, author, category_id, publisher, publication_year, price, stock_quantity, description) VALUES
('978-0-123456-47-2', 'The Great Adventure', 'John Smith', 1, 'Penguin Random House', 2023, 29.99, 50, 'An exciting adventure novel'),
('978-0-123456-48-9', 'Business Strategy', 'Jane Doe', 4, 'HarperCollins', 2023, 39.99, 30, 'Comprehensive business strategy guide'),
('978-0-123456-49-6', 'Programming Basics', 'Mike Johnson', 5, 'Simon & Schuster', 2023, 49.99, 25, 'Introduction to programming concepts'),
('978-0-123456-50-2', 'Space Exploration', 'Sarah Wilson', 3, 'Macmillan Publishers', 2023, 34.99, 40, 'Futuristic space exploration story'),
('978-0-123456-51-9', 'World History', 'David Brown', 6, 'Hachette Book Group', 2023, 44.99, 35, 'Comprehensive world history book');

-- Insert sample customers
INSERT INTO customers (first_name, last_name, email, phone, address) VALUES
('Alice', 'Johnson', 'alice.johnson@email.com', '+1-555-0201', '123 Main St, New York, NY'),
('Bob', 'Smith', 'bob.smith@email.com', '+1-555-0202', '456 Oak Ave, Los Angeles, CA'),
('Carol', 'Davis', 'carol.davis@email.com', '+1-555-0203', '789 Pine St, Chicago, IL'),
('David', 'Wilson', 'david.wilson@email.com', '+1-555-0204', '321 Elm Rd, Houston, TX'),
('Eva', 'Brown', 'eva.brown@email.com', '+1-555-0205', '654 Maple Dr, Phoenix, AZ');

-- Insert sample admin user (password: admin123)
INSERT INTO users (username, email, password_hash, role_id) VALUES
('admin', 'admin@pahana.com', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 1);

-- Insert admin profile
INSERT INTO user_profiles (user_id, first_name, last_name, phone, address) VALUES
(1, 'Admin', 'User', '+1-555-0000', 'System Administration');

-- Insert sample regular user (password: user123)
INSERT INTO users (username, email, password_hash, role_id) VALUES
('user', 'user@pahana.com', '3ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 2);

-- Insert user profile
INSERT INTO user_profiles (user_id, first_name, last_name, phone, address) VALUES
(2, 'Regular', 'User', '+1-555-0001', 'User Address');

-- Display setup completion message
SELECT 'Database setup completed successfully!' AS status;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_books FROM books;
SELECT COUNT(*) AS total_customers FROM customers; 
