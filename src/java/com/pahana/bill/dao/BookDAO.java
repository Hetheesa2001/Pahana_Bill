package com.pahana.bill.dao;

import com.pahana.bill.config.DatabaseConfig;
import com.pahana.bill.model.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.math.BigDecimal;

/**
 * Book Data Access Object using Repository Pattern
 * Handles all database operations for Book entity
 */
public class BookDAO {
    private static final Logger LOGGER = Logger.getLogger(BookDAO.class.getName());
    private final DatabaseConfig dbConfig;
    
    public BookDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    /**
     * Create a new book
     */
    public boolean createBook(Book book) {
        String sql = """
            INSERT INTO books (isbn, title, author, category_id, publisher, 
                             publication_year, price, stock_quantity, description)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setInt(4, book.getCategoryId());
            pstmt.setString(5, book.getPublisher());
            pstmt.setInt(6, book.getPublicationYear());
            pstmt.setBigDecimal(7, book.getPrice());
            pstmt.setInt(8, book.getStockQuantity());
            pstmt.setString(9, book.getDescription());
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating book", e);
            return false;
        }
    }
    
    /**
     * Get book by ID
     */
    public Book getBookById(int bookId) {
        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, 
                   b.publisher, b.publication_year, b.price, b.stock_quantity, 
                   b.description, b.created_at, b.updated_at, c.category_name
            FROM books b
            LEFT JOIN categories c ON b.category_id = c.category_id
            WHERE b.book_id = ?
        """;
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting book by ID", e);
        }
        
        return null;
    }
    
    /**
     * Get all books
     */
    public List<Book> getAllBooks() {
        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, 
                   b.publisher, b.publication_year, b.price, b.stock_quantity, 
                   b.description, b.created_at, b.updated_at, c.category_name
            FROM books b
            LEFT JOIN categories c ON b.category_id = c.category_id
            ORDER BY b.created_at DESC
        """;
        
        List<Book> books = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting all books", e);
        }
        
        return books;
    }
    
    /**
     * Search books by title, author, or ISBN
     */
    public List<Book> searchBooks(String searchTerm) {
        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, 
                   b.publisher, b.publication_year, b.price, b.stock_quantity, 
                   b.description, b.created_at, b.updated_at, c.category_name
            FROM books b
            LEFT JOIN categories c ON b.category_id = c.category_id
            WHERE b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ?
            ORDER BY b.title ASC
        """;
        
        List<Book> books = new ArrayList<>();
        String searchPattern = "%" + searchTerm + "%";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching books", e);
        }
        
        return books;
    }
    
    /**
     * Get books by category
     */
    public List<Book> getBooksByCategory(int categoryId) {
        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, 
                   b.publisher, b.publication_year, b.price, b.stock_quantity, 
                   b.description, b.created_at, b.updated_at, c.category_name
            FROM books b
            LEFT JOIN categories c ON b.category_id = c.category_id
            WHERE b.category_id = ?
            ORDER BY b.title ASC
        """;
        
        List<Book> books = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting books by category", e);
        }
        
        return books;
    }
    
    /**
     * Update book
     */
    public boolean updateBook(Book book) {
        String sql = """
            UPDATE books SET isbn = ?, title = ?, author = ?, category_id = ?, 
                           publisher = ?, publication_year = ?, price = ?, 
                           stock_quantity = ?, description = ?
            WHERE book_id = ?
        """;
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setInt(4, book.getCategoryId());
            pstmt.setString(5, book.getPublisher());
            pstmt.setInt(6, book.getPublicationYear());
            pstmt.setBigDecimal(7, book.getPrice());
            pstmt.setInt(8, book.getStockQuantity());
            pstmt.setString(9, book.getDescription());
            pstmt.setInt(10, book.getBookId());
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating book", e);
            return false;
        }
    }
    
    /**
     * Update book stock quantity
     */
    public boolean updateStockQuantity(int bookId, int newQuantity) {
        String sql = "UPDATE books SET stock_quantity = ? WHERE book_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, bookId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating stock quantity", e);
            return false;
        }
    }
    
    /**
     * Delete book
     */
    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting book", e);
            return false;
        }
    }
    
    /**
     * Check if ISBN exists
     */
    public boolean isbnExists(String isbn) {
        String sql = "SELECT COUNT(*) FROM books WHERE isbn = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking ISBN existence", e);
        }
        
        return false;
    }
    
    /**
     * Get books with low stock (less than 10)
     */
    public List<Book> getBooksWithLowStock() {
        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, 
                   b.publisher, b.publication_year, b.price, b.stock_quantity, 
                   b.description, b.created_at, b.updated_at, c.category_name
            FROM books b
            LEFT JOIN categories c ON b.category_id = c.category_id
            WHERE b.stock_quantity < 10
            ORDER BY b.stock_quantity ASC
        """;
        
        List<Book> books = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting books with low stock", e);
        }
        
        return books;
    }
    
    /**
     * Update book stock quantity
     */
    public boolean updateBookStock(int bookId, int newStock) {
        String sql = "UPDATE books SET stock_quantity = ?, updated_at = NOW() WHERE book_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, newStock);
            pstmt.setInt(2, bookId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating book stock: " + bookId, e);
            return false;
        }
    }
    
    /**
     * Map ResultSet to Book object
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        return new Book.Builder()
                .bookId(rs.getInt("book_id"))
                .isbn(rs.getString("isbn"))
                .title(rs.getString("title"))
                .author(rs.getString("author"))
                .categoryId(rs.getInt("category_id"))
                .categoryName(rs.getString("category_name"))
                .publisher(rs.getString("publisher"))
                .publicationYear(rs.getInt("publication_year"))
                .price(rs.getBigDecimal("price"))
                .stockQuantity(rs.getInt("stock_quantity"))
                .description(rs.getString("description"))
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
                .build();
    }
} 