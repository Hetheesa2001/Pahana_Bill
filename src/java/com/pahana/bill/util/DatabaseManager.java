package com.pahana.bill.util;

import com.pahana.bill.config.DatabaseConfig;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Database Manager for handling database initialization and connections
 * Implements proper database normalization (3NF)
 * Uses DatabaseConfig for MySQL Workbench compatibility
 * Includes advanced database features: stored procedures, functions, triggers, views
 */
public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    
    public static Connection getConnection() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }
    
    public static void initializeDatabase() {
        try {
            // Test database connection first
            if (!DatabaseConfig.getInstance().testConnection()) {
                LOGGER.log(Level.SEVERE, "Database connection test failed. Please check MySQL Workbench connection.");
                return;
            }
            
            createTables();
            createIndexes();
            createStoredProcedures();
            createFunctions();
            createTriggers();
            createViews();
            insertSampleData();
            LOGGER.info("Database initialized successfully with advanced features and proper normalization");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database initialization error", e);
        }
    }
    
    private static void createTables() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // User Roles table (1NF - Atomic values)
            String createUserRolesTable = """
                CREATE TABLE IF NOT EXISTS user_roles (
                    role_id INT AUTO_INCREMENT PRIMARY KEY,
                    role_name VARCHAR(50) UNIQUE NOT NULL,
                    role_description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Users table (2NF - No partial dependencies)
            String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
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
                )
            """;
            
            // User Profiles table (3NF - No transitive dependencies)
            String createUserProfilesTable = """
                CREATE TABLE IF NOT EXISTS user_profiles (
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
                )
            """;
            
            // Categories table (1NF)
            String createCategoriesTable = """
                CREATE TABLE IF NOT EXISTS categories (
                    category_id INT AUTO_INCREMENT PRIMARY KEY,
                    category_name VARCHAR(100) UNIQUE NOT NULL,
                    description TEXT,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_category_name (category_name)
                )
            """;
            
            // Publishers table (1NF)
            String createPublishersTable = """
                CREATE TABLE IF NOT EXISTS publishers (
                    publisher_id INT AUTO_INCREMENT PRIMARY KEY,
                    publisher_name VARCHAR(100) UNIQUE NOT NULL,
                    contact_email VARCHAR(100),
                    contact_phone VARCHAR(20),
                    address TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_publisher_name (publisher_name)
                )
            """;
            
            // Books table (2NF - No partial dependencies)
            String createBooksTable = """
                CREATE TABLE IF NOT EXISTS books (
                    book_id INT AUTO_INCREMENT PRIMARY KEY,
                    isbn VARCHAR(13) UNIQUE NOT NULL,
                    title VARCHAR(255) NOT NULL,
                    author VARCHAR(255) NOT NULL,
                    category_id INT NOT NULL,
                    publisher_id INT NOT NULL,
                    publication_year INT,
                    price DECIMAL(10,2) NOT NULL,
                    stock_quantity INT NOT NULL DEFAULT 0,
                    min_stock_level INT DEFAULT 5,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (category_id) REFERENCES categories(category_id),
                    FOREIGN KEY (publisher_id) REFERENCES publishers(publisher_id),
                    INDEX idx_isbn (isbn),
                    INDEX idx_title (title),
                    INDEX idx_author (author),
                    INDEX idx_category_id (category_id),
                    INDEX idx_publisher_id (publisher_id),
                    INDEX idx_price (price),
                    INDEX idx_stock_quantity (stock_quantity)
                )
            """;
            
            // Customer Types table (1NF)
            String createCustomerTypesTable = """
                CREATE TABLE IF NOT EXISTS customer_types (
                    type_id INT AUTO_INCREMENT PRIMARY KEY,
                    type_name VARCHAR(50) UNIQUE NOT NULL,
                    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Customers table (2NF)
            String createCustomersTable = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id INT AUTO_INCREMENT PRIMARY KEY,
                    account_number VARCHAR(20) UNIQUE NOT NULL,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    email VARCHAR(100),
                    phone VARCHAR(20),
                    type_id INT NOT NULL,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (type_id) REFERENCES customer_types(type_id),
                    INDEX idx_account_number (account_number),
                    INDEX idx_email (email),
                    INDEX idx_type_id (type_id)
                )
            """;
            
            // Customer Addresses table (3NF)
            String createCustomerAddressesTable = """
                CREATE TABLE IF NOT EXISTS customer_addresses (
                    address_id INT AUTO_INCREMENT PRIMARY KEY,
                    customer_id INT NOT NULL,
                    address_type ENUM('billing', 'shipping') DEFAULT 'billing',
                    street_address TEXT NOT NULL,
                    city VARCHAR(100) NOT NULL,
                    state VARCHAR(100),
                    postal_code VARCHAR(20),
                    country VARCHAR(100) DEFAULT 'Sri Lanka',
                    is_default BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
                    INDEX idx_customer_id (customer_id),
                    INDEX idx_address_type (address_type)
                )
            """;
            
            // Order Status table (1NF)
            String createOrderStatusTable = """
                CREATE TABLE IF NOT EXISTS order_status (
                    status_id INT AUTO_INCREMENT PRIMARY KEY,
                    status_name VARCHAR(50) UNIQUE NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Payment Methods table (1NF)
            String createPaymentMethodsTable = """
                CREATE TABLE IF NOT EXISTS payment_methods (
                    method_id INT AUTO_INCREMENT PRIMARY KEY,
                    method_name VARCHAR(50) UNIQUE NOT NULL,
                    description TEXT,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Orders table (2NF)
            String createOrdersTable = """
                CREATE TABLE IF NOT EXISTS orders (
                    order_id INT AUTO_INCREMENT PRIMARY KEY,
                    order_number VARCHAR(20) UNIQUE NOT NULL,
                    customer_id INT NOT NULL,
                    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    total_amount DECIMAL(10,2) NOT NULL,
                    discount_amount DECIMAL(10,2) DEFAULT 0.00,
                    tax_amount DECIMAL(10,2) DEFAULT 0.00,
                    final_amount DECIMAL(10,2) NOT NULL,
                    status_id INT NOT NULL,
                    payment_method_id INT,
                    notes TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
                    FOREIGN KEY (status_id) REFERENCES order_status(status_id),
                    FOREIGN KEY (payment_method_id) REFERENCES payment_methods(method_id),
                    INDEX idx_order_number (order_number),
                    INDEX idx_customer_id (customer_id),
                    INDEX idx_order_date (order_date),
                    INDEX idx_status_id (status_id)
                )
            """;
            
            // Order Items table (3NF)
            String createOrderItemsTable = """
                CREATE TABLE IF NOT EXISTS order_items (
                    item_id INT AUTO_INCREMENT PRIMARY KEY,
                    order_id INT NOT NULL,
                    book_id INT NOT NULL,
                    quantity INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    total_price DECIMAL(10,2) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
                    FOREIGN KEY (book_id) REFERENCES books(book_id),
                    INDEX idx_order_id (order_id),
                    INDEX idx_book_id (book_id)
                )
            """;
            
            // Bill Status table (1NF)
            String createBillStatusTable = """
                CREATE TABLE IF NOT EXISTS bill_status (
                    status_id INT AUTO_INCREMENT PRIMARY KEY,
                    status_name VARCHAR(50) UNIQUE NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Bills table (2NF)
            String createBillsTable = """
                CREATE TABLE IF NOT EXISTS bills (
                    bill_id INT AUTO_INCREMENT PRIMARY KEY,
                    bill_number VARCHAR(20) UNIQUE NOT NULL,
                    order_id INT NOT NULL,
                    customer_id INT NOT NULL,
                    bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    due_date DATE NOT NULL,
                    total_amount DECIMAL(10,2) NOT NULL,
                    paid_amount DECIMAL(10,2) DEFAULT 0.00,
                    remaining_amount DECIMAL(10,2) NOT NULL,
                    status_id INT NOT NULL,
                    payment_terms TEXT,
                    notes TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id),
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
                    FOREIGN KEY (status_id) REFERENCES bill_status(status_id),
                    INDEX idx_bill_number (bill_number),
                    INDEX idx_order_id (order_id),
                    INDEX idx_customer_id (customer_id),
                    INDEX idx_bill_date (bill_date),
                    INDEX idx_due_date (due_date),
                    INDEX idx_status_id (status_id)
                )
            """;
            
            // Refund Status table (1NF)
            String createRefundStatusTable = """
                CREATE TABLE IF NOT EXISTS refund_status (
                    status_id INT AUTO_INCREMENT PRIMARY KEY,
                    status_name VARCHAR(50) UNIQUE NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            // Refunds table (2NF)
            String createRefundsTable = """
                CREATE TABLE IF NOT EXISTS refunds (
                    refund_id INT AUTO_INCREMENT PRIMARY KEY,
                    refund_number VARCHAR(20) UNIQUE NOT NULL,
                    order_id INT NOT NULL,
                    customer_id INT NOT NULL,
                    refund_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    refund_amount DECIMAL(10,2) NOT NULL,
                    reason TEXT NOT NULL,
                    status_id INT NOT NULL,
                    processed_by INT,
                    processed_date TIMESTAMP NULL,
                    notes TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id),
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
                    FOREIGN KEY (status_id) REFERENCES refund_status(status_id),
                    FOREIGN KEY (processed_by) REFERENCES users(user_id),
                    INDEX idx_refund_number (refund_number),
                    INDEX idx_order_id (order_id),
                    INDEX idx_customer_id (customer_id),
                    INDEX idx_refund_date (refund_date),
                    INDEX idx_status_id (status_id)
                )
            """;
            
            // Execute all table creation statements
            stmt.execute(createUserRolesTable);
            stmt.execute(createUsersTable);
            stmt.execute(createUserProfilesTable);
            stmt.execute(createCategoriesTable);
            stmt.execute(createPublishersTable);
            stmt.execute(createBooksTable);
            stmt.execute(createCustomerTypesTable);
            stmt.execute(createCustomersTable);
            stmt.execute(createCustomerAddressesTable);
            stmt.execute(createOrderStatusTable);
            stmt.execute(createPaymentMethodsTable);
            stmt.execute(createOrdersTable);
            stmt.execute(createOrderItemsTable);
            stmt.execute(createBillStatusTable);
            stmt.execute(createBillsTable);
            stmt.execute(createRefundStatusTable);
            stmt.execute(createRefundsTable);
            
            LOGGER.info("All tables created successfully with proper normalization");
        }
    }
    
    private static void createIndexes() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Additional composite indexes for better performance
            String[] indexes = {
                "CREATE INDEX idx_books_category_price ON books(category_id, price)",
                "CREATE INDEX idx_books_stock_active ON books(stock_quantity, is_active)",
                "CREATE INDEX idx_orders_customer_date ON orders(customer_id, order_date)",
                "CREATE INDEX idx_bills_customer_status ON bills(customer_id, status_id)",
                "CREATE INDEX idx_customers_type_active ON customers(type_id, is_active)",
                "CREATE INDEX idx_users_role_active ON users(role_id, is_active)"
            };
            
            for (String index : indexes) {
                try {
                    stmt.execute(index);
                } catch (SQLException e) {
                    // Index might already exist, continue
                    LOGGER.log(Level.WARNING, "Index creation warning: " + e.getMessage());
                }
            }
            
            LOGGER.info("Additional indexes created for performance optimization");
        }
    }
    
    private static void createStoredProcedures() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Stored Procedure: Get Low Stock Books
            String createLowStockProcedure = """
                CREATE PROCEDURE IF NOT EXISTS GetLowStockBooks()
                BEGIN
                    SELECT 
                        b.book_id,
                        b.isbn,
                        b.title,
                        b.author,
                        c.category_name,
                        p.publisher_name,
                        b.stock_quantity,
                        b.min_stock_level,
                        (b.min_stock_level - b.stock_quantity) as needed_quantity
                    FROM books b
                    JOIN categories c ON b.category_id = c.category_id
                    JOIN publishers p ON b.publisher_id = p.publisher_id
                    WHERE b.stock_quantity <= b.min_stock_level
                    AND b.is_active = TRUE
                    ORDER BY (b.min_stock_level - b.stock_quantity) DESC;
                END
            """;
            
            // Stored Procedure: Get Customer Purchase History
            String createCustomerHistoryProcedure = """
                CREATE PROCEDURE IF NOT EXISTS GetCustomerPurchaseHistory(IN customerId INT)
                BEGIN
                    SELECT 
                        o.order_id,
                        o.order_number,
                        o.order_date,
                        o.total_amount,
                        o.final_amount,
                        os.status_name,
                        COUNT(oi.item_id) as items_count
                    FROM orders o
                    JOIN order_status os ON o.status_id = os.status_id
                    LEFT JOIN order_items oi ON o.order_id = oi.order_id
                    WHERE o.customer_id = customerId
                    GROUP BY o.order_id
                    ORDER BY o.order_date DESC;
                END
            """;
            
            // Stored Procedure: Get Sales Report
            String createSalesReportProcedure = """
                CREATE PROCEDURE IF NOT EXISTS GetSalesReport(
                    IN startDate DATE,
                    IN endDate DATE
                )
                BEGIN
                    SELECT 
                        DATE(o.order_date) as sale_date,
                        COUNT(DISTINCT o.order_id) as total_orders,
                        COUNT(oi.item_id) as total_items,
                        SUM(oi.total_price) as total_revenue,
                        AVG(oi.unit_price) as avg_item_price
                    FROM orders o
                    JOIN order_items oi ON o.order_id = oi.order_id
                    WHERE DATE(o.order_date) BETWEEN startDate AND endDate
                    AND o.status_id IN (SELECT status_id FROM order_status WHERE status_name IN ('completed', 'shipped'))
                    GROUP BY DATE(o.order_date)
                    ORDER BY sale_date DESC;
                END
            """;
            
            // Stored Procedure: Update Book Stock
            String createUpdateStockProcedure = """
                CREATE PROCEDURE IF NOT EXISTS UpdateBookStock(
                    IN bookId INT,
                    IN quantityChange INT
                )
                BEGIN
                    DECLARE current_stock INT;
                    DECLARE new_stock INT;
                    
                    SELECT stock_quantity INTO current_stock 
                    FROM books WHERE book_id = bookId;
                    
                    SET new_stock = current_stock + quantityChange;
                    
                    IF new_stock >= 0 THEN
                        UPDATE books 
                        SET stock_quantity = new_stock,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE book_id = bookId;
                        
                        SELECT 'SUCCESS' as result, new_stock as new_quantity;
                    ELSE
                        SELECT 'ERROR' as result, 'Insufficient stock' as message;
                    END IF;
                END
            """;
            
            // Execute stored procedures
            stmt.execute(createLowStockProcedure);
            stmt.execute(createCustomerHistoryProcedure);
            stmt.execute(createSalesReportProcedure);
            stmt.execute(createUpdateStockProcedure);
            
            LOGGER.info("Stored procedures created for business logic");
        }
    }
    
    private static void createFunctions() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Function: Calculate Order Total
            String createOrderTotalFunction = """
                CREATE FUNCTION IF NOT EXISTS CalculateOrderTotal(orderId INT)
                RETURNS DECIMAL(10,2)
                DETERMINISTIC
                BEGIN
                    DECLARE total DECIMAL(10,2);
                    
                    SELECT COALESCE(SUM(total_price), 0) INTO total
                    FROM order_items
                    WHERE order_id = orderId;
                    
                    RETURN total;
                END
            """;
            
            // Function: Get Customer Discount
            String createCustomerDiscountFunction = """
                CREATE FUNCTION IF NOT EXISTS GetCustomerDiscount(customerId INT)
                RETURNS DECIMAL(5,2)
                DETERMINISTIC
                BEGIN
                    DECLARE discount DECIMAL(5,2);
                    
                    SELECT ct.discount_percentage INTO discount
                    FROM customers c
                    JOIN customer_types ct ON c.type_id = ct.type_id
                    WHERE c.customer_id = customerId;
                    
                    RETURN COALESCE(discount, 0.00);
                END
            """;
            
            // Function: Check Book Availability
            String createBookAvailabilityFunction = """
                CREATE FUNCTION IF NOT EXISTS CheckBookAvailability(bookId INT)
                RETURNS BOOLEAN
                DETERMINISTIC
                BEGIN
                    DECLARE available BOOLEAN;
                    
                    SELECT (stock_quantity > 0 AND is_active = TRUE) INTO available
                    FROM books
                    WHERE book_id = bookId;
                    
                    RETURN COALESCE(available, FALSE);
                END
            """;
            
            // Execute functions
            stmt.execute(createOrderTotalFunction);
            stmt.execute(createCustomerDiscountFunction);
            stmt.execute(createBookAvailabilityFunction);
            
            LOGGER.info("Database functions created for business calculations");
        }
    }
    
    private static void createTriggers() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Trigger: Update order total when items change
            String createOrderTotalTrigger = """
                CREATE TRIGGER IF NOT EXISTS UpdateOrderTotal
                AFTER INSERT ON order_items
                FOR EACH ROW
                BEGIN
                    UPDATE orders 
                    SET total_amount = CalculateOrderTotal(NEW.order_id),
                        updated_at = CURRENT_TIMESTAMP
                    WHERE order_id = NEW.order_id;
                END
            """;
            
            // Trigger: Update order total when items are deleted
            String createOrderTotalDeleteTrigger = """
                CREATE TRIGGER IF NOT EXISTS UpdateOrderTotalDelete
                AFTER DELETE ON order_items
                FOR EACH ROW
                BEGIN
                    UPDATE orders 
                    SET total_amount = CalculateOrderTotal(OLD.order_id),
                        updated_at = CURRENT_TIMESTAMP
                    WHERE order_id = OLD.order_id;
                END
            """;
            
            // Trigger: Log book stock changes
            String createStockLogTrigger = """
                CREATE TRIGGER IF NOT EXISTS LogStockChanges
                AFTER UPDATE ON books
                FOR EACH ROW
                BEGIN
                    IF OLD.stock_quantity != NEW.stock_quantity THEN
                        INSERT INTO stock_log (book_id, old_quantity, new_quantity, change_date)
                        VALUES (NEW.book_id, OLD.stock_quantity, NEW.stock_quantity, CURRENT_TIMESTAMP);
                    END IF;
                END
            """;
            
            // Create stock_log table for trigger
            String createStockLogTable = """
                CREATE TABLE IF NOT EXISTS stock_log (
                    log_id INT AUTO_INCREMENT PRIMARY KEY,
                    book_id INT NOT NULL,
                    old_quantity INT NOT NULL,
                    new_quantity INT NOT NULL,
                    change_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (book_id) REFERENCES books(book_id),
                    INDEX idx_book_id (book_id),
                    INDEX idx_change_date (change_date)
                )
            """;
            
            // Execute triggers
            stmt.execute(createStockLogTable);
            stmt.execute(createOrderTotalTrigger);
            stmt.execute(createOrderTotalDeleteTrigger);
            stmt.execute(createStockLogTrigger);
            
            LOGGER.info("Database triggers created for automatic data maintenance");
        }
    }
    
    private static void createViews() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // View: Book Inventory Summary
            String createBookInventoryView = """
                CREATE OR REPLACE VIEW book_inventory_summary AS
                SELECT 
                    b.book_id,
                    b.isbn,
                    b.title,
                    b.author,
                    c.category_name,
                    p.publisher_name,
                    b.price,
                    b.stock_quantity,
                    b.min_stock_level,
                    CASE 
                        WHEN b.stock_quantity = 0 THEN 'Out of Stock'
                        WHEN b.stock_quantity <= b.min_stock_level THEN 'Low Stock'
                        ELSE 'In Stock'
                    END as stock_status
                FROM books b
                JOIN categories c ON b.category_id = c.category_id
                JOIN publishers p ON b.publisher_id = p.publisher_id
                WHERE b.is_active = TRUE
            """;
            
            // View: Customer Summary
            String createCustomerSummaryView = """
                CREATE OR REPLACE VIEW customer_summary AS
                SELECT 
                    c.customer_id,
                    c.account_number,
                    CONCAT(c.first_name, ' ', c.last_name) as full_name,
                    c.email,
                    c.phone,
                    ct.type_name,
                    ct.discount_percentage,
                    COUNT(o.order_id) as total_orders,
                    COALESCE(SUM(o.final_amount), 0) as total_spent,
                    MAX(o.order_date) as last_order_date
                FROM customers c
                JOIN customer_types ct ON c.type_id = ct.type_id
                LEFT JOIN orders o ON c.customer_id = o.customer_id
                WHERE c.is_active = TRUE
                GROUP BY c.customer_id
            """;
            
            // View: Sales Summary
            String createSalesSummaryView = """
                CREATE OR REPLACE VIEW sales_summary AS
                SELECT 
                    DATE(o.order_date) as sale_date,
                    COUNT(DISTINCT o.order_id) as orders_count,
                    COUNT(oi.item_id) as items_sold,
                    SUM(oi.total_price) as revenue,
                    AVG(oi.unit_price) as avg_price,
                    COUNT(DISTINCT o.customer_id) as unique_customers
                FROM orders o
                JOIN order_items oi ON o.order_id = oi.order_id
                JOIN order_status os ON o.status_id = os.status_id
                WHERE os.status_name IN ('completed', 'shipped')
                GROUP BY DATE(o.order_date)
            """;
            
            // View: Outstanding Bills
            String createOutstandingBillsView = """
                CREATE OR REPLACE VIEW outstanding_bills AS
                SELECT 
                    b.bill_id,
                    b.bill_number,
                    c.account_number,
                    CONCAT(c.first_name, ' ', c.last_name) as customer_name,
                    b.bill_date,
                    b.due_date,
                    b.total_amount,
                    b.paid_amount,
                    b.remaining_amount,
                    bs.status_name,
                    DATEDIFF(b.due_date, CURRENT_DATE) as days_overdue
                FROM bills b
                JOIN customers c ON b.customer_id = c.customer_id
                JOIN bill_status bs ON b.status_id = bs.status_id
                WHERE b.remaining_amount > 0
                ORDER BY b.due_date ASC
            """;
            
            // Execute views
            stmt.execute(createBookInventoryView);
            stmt.execute(createCustomerSummaryView);
            stmt.execute(createSalesSummaryView);
            stmt.execute(createOutstandingBillsView);
            
            LOGGER.info("Database views created for simplified data access");
        }
    }
    
    private static void insertSampleData() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Insert user roles
            String insertUserRoles = """
                INSERT IGNORE INTO user_roles (role_name, role_description) VALUES
                ('admin', 'Administrator with full system access'),
                ('user', 'Regular user with limited access'),
                ('manager', 'Manager with elevated permissions')
            """;
            
            // Insert sample categories
            String insertCategories = """
                INSERT IGNORE INTO categories (category_name, description) VALUES
                ('Fiction', 'Fictional literature and novels'),
                ('Non-Fiction', 'Non-fictional books and reference materials'),
                ('Science', 'Scientific books and research materials'),
                ('Technology', 'Technology and computer science books'),
                ('Business', 'Business and management books'),
                ('Education', 'Educational and academic books'),
                ('History', 'Historical books and documents'),
                ('Philosophy', 'Philosophical texts and theories')
            """;
            
            // Insert sample publishers
            String insertPublishers = """
                INSERT IGNORE INTO publishers (publisher_name, contact_email, contact_phone) VALUES
                ('Bloomsbury', 'contact@bloomsbury.com', '+44-20-7494-2111'),
                ('Allen & Unwin', 'info@allenandunwin.com', '+61-2-8425-0100'),
                ('Little, Brown and Company', 'info@littlebrown.com', '+1-212-364-1100'),
                ('J. B. Lippincott & Co.', 'info@lippincott.com', '+1-215-238-4200'),
                ('Secker & Warburg', 'info@secker.co.uk', '+44-20-7840-8400'),
                ('Charles Scribner''s Sons', 'info@scribner.com', '+1-212-632-4915'),
                ('T. Egerton, Whitehall', 'info@egerton.com', '+44-20-7930-4832')
            """;
            
            // Insert sample books
            String insertBooks = """
                INSERT IGNORE INTO books (isbn, title, author, category_id, publisher_id, publication_year, price, stock_quantity, description) VALUES
                ('978-0-7475-3269-9', 'Harry Potter and the Philosopher''s Stone', 'J.K. Rowling', 1, 1, 1997, 12.99, 50, 'The first book in the Harry Potter series'),
                ('978-0-7475-3270-5', 'Harry Potter and the Chamber of Secrets', 'J.K. Rowling', 1, 1, 1998, 13.99, 45, 'The second book in the Harry Potter series'),
                ('978-0-7475-3271-2', 'Harry Potter and the Prisoner of Azkaban', 'J.K. Rowling', 1, 1, 1999, 14.99, 40, 'The third book in the Harry Potter series'),
                ('978-0-7475-3272-9', 'Harry Potter and the Goblet of Fire', 'J.K. Rowling', 1, 1, 2000, 15.99, 35, 'The fourth book in the Harry Potter series'),
                ('978-0-7475-3273-6', 'Harry Potter and the Order of the Phoenix', 'J.K. Rowling', 1, 1, 2003, 16.99, 30, 'The fifth book in the Harry Potter series'),
                ('978-0-7475-3274-3', 'Harry Potter and the Half-Blood Prince', 'J.K. Rowling', 1, 1, 2005, 17.99, 25, 'The sixth book in the Harry Potter series'),
                ('978-0-7475-3275-0', 'Harry Potter and the Deathly Hallows', 'J.K. Rowling', 1, 1, 2007, 18.99, 20, 'The seventh book in the Harry Potter series'),
                ('978-0-7475-3276-7', 'The Hobbit', 'J.R.R. Tolkien', 1, 2, 1937, 11.99, 30, 'A fantasy novel about Bilbo Baggins'),
                ('978-0-7475-3277-4', 'The Lord of the Rings', 'J.R.R. Tolkien', 1, 2, 1954, 19.99, 25, 'An epic high-fantasy novel'),
                ('978-0-7475-3278-1', 'The Catcher in the Rye', 'J.D. Salinger', 1, 3, 1951, 9.99, 40, 'A classic coming-of-age story'),
                ('978-0-7475-3279-8', 'To Kill a Mockingbird', 'Harper Lee', 1, 4, 1960, 10.99, 35, 'A story of racial injustice'),
                ('978-0-7475-3280-4', '1984', 'George Orwell', 1, 5, 1949, 8.99, 45, 'A dystopian social science fiction novel'),
                ('978-0-7475-3281-1', 'Animal Farm', 'George Orwell', 1, 5, 1945, 7.99, 50, 'An allegorical novella'),
                ('978-0-7475-3282-8', 'The Great Gatsby', 'F. Scott Fitzgerald', 1, 6, 1925, 9.99, 40, 'A story of the Jazz Age'),
                ('978-0-7475-3283-5', 'Pride and Prejudice', 'Jane Austen', 1, 7, 1813, 8.99, 35, 'A romantic novel of manners')
            """;
            
            // Insert customer types
            String insertCustomerTypes = """
                INSERT IGNORE INTO customer_types (type_name, discount_percentage) VALUES
                ('Regular', 0.00),
                ('Premium', 10.00),
                ('VIP', 20.00),
                ('Student', 15.00)
            """;
            
            // Insert sample customers
            String insertCustomers = """
                INSERT IGNORE INTO customers (first_name, last_name, email, phone, type_id) VALUES
                ('John', 'Doe', 'john.doe@email.com', '555-0101', 1),
                ('Jane', 'Smith', 'jane.smith@email.com', '555-0102', 2),
                ('Bob', 'Johnson', 'bob.johnson@email.com', '555-0103', 1),
                ('Alice', 'Brown', 'alice.brown@email.com', '555-0104', 3),
                ('Charlie', 'Wilson', 'charlie.wilson@email.com', '555-0105', 4)
            """;
            
            // Insert order statuses
            String insertOrderStatus = """
                INSERT IGNORE INTO order_status (status_name, description) VALUES
                ('pending', 'Order is pending confirmation'),
                ('processing', 'Order is being processed'),
                ('shipped', 'Order has been shipped'),
                ('delivered', 'Order has been delivered'),
                ('cancelled', 'Order has been cancelled'),
                ('refunded', 'Order has been refunded')
            """;
            
            // Insert payment methods
            String insertPaymentMethods = """
                INSERT IGNORE INTO payment_methods (method_name, description) VALUES
                ('cash', 'Cash payment'),
                ('card', 'Credit/Debit card payment'),
                ('online', 'Online payment'),
                ('bank_transfer', 'Bank transfer payment')
            """;
            
            // Insert bill statuses
            String insertBillStatus = """
                INSERT IGNORE INTO bill_status (status_name, description) VALUES
                ('pending', 'Bill is pending payment'),
                ('paid', 'Bill has been paid'),
                ('overdue', 'Bill is overdue'),
                ('cancelled', 'Bill has been cancelled'),
                ('refunded', 'Bill has been refunded')
            """;
            
            // Insert refund statuses
            String insertRefundStatus = """
                INSERT IGNORE INTO refund_status (status_name, description) VALUES
                ('pending', 'Refund is pending approval'),
                ('approved', 'Refund has been approved'),
                ('rejected', 'Refund has been rejected'),
                ('completed', 'Refund has been completed')
            """;
            
            stmt.execute(insertUserRoles);
            stmt.execute(insertCategories);
            stmt.execute(insertPublishers);
            stmt.execute(insertBooks);
            stmt.execute(insertCustomerTypes);
            stmt.execute(insertCustomers);
            stmt.execute(insertOrderStatus);
            stmt.execute(insertPaymentMethods);
            stmt.execute(insertBillStatus);
            stmt.execute(insertRefundStatus);
            
        }
    }
} 