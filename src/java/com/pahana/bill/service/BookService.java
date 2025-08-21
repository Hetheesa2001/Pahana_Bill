package com.pahana.bill.service;

import com.pahana.bill.dao.BookDAO;
import com.pahana.bill.model.Book;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Book Service Layer using Service Pattern
 * Handles business logic for Book operations
 */
public class BookService {
    private static final Logger LOGGER = Logger.getLogger(BookService.class.getName());
    private final BookDAO bookDAO;
    
    public BookService() {
        this.bookDAO = new BookDAO();
    }
    
    /**
     * Create a new book with validation
     */
    public ServiceResult<Book> createBook(String isbn, String title, String author, 
                                        int categoryId, String publisher, int publicationYear, 
                                        BigDecimal price, int stockQuantity, String description) {
        try {
            // Validate input parameters
            if (isbn == null || isbn.trim().isEmpty()) {
                return new ServiceResult<>(false, "ISBN is required", null);
            }
            
            if (title == null || title.trim().isEmpty()) {
                return new ServiceResult<>(false, "Title is required", null);
            }
            
            if (author == null || author.trim().isEmpty()) {
                return new ServiceResult<>(false, "Author is required", null);
            }
            
            if (publisher == null || publisher.trim().isEmpty()) {
                return new ServiceResult<>(false, "Publisher is required", null);
            }
            
            if (publicationYear < 1900 || publicationYear > 2024) {
                return new ServiceResult<>(false, "Publication year must be between 1900 and 2024", null);
            }
            
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                return new ServiceResult<>(false, "Price must be greater than zero", null);
            }
            
            if (stockQuantity < 0) {
                return new ServiceResult<>(false, "Stock quantity cannot be negative", null);
            }
            
            // Check if ISBN already exists
            if (bookDAO.isbnExists(isbn.trim())) {
                return new ServiceResult<>(false, "ISBN already exists", null);
            }
            
            // Create book object
            Book book = new Book.Builder()
                    .isbn(isbn.trim())
                    .title(title.trim())
                    .author(author.trim())
                    .categoryId(categoryId)
                    .publisher(publisher.trim())
                    .publicationYear(publicationYear)
                    .price(price)
                    .stockQuantity(stockQuantity)
                    .description(description != null ? description.trim() : "")
                    .build();
            
            // Save to database
            boolean success = bookDAO.createBook(book);
            
            if (success) {
                return new ServiceResult<>(true, "Book created successfully", book);
            } else {
                return new ServiceResult<>(false, "Failed to create book", null);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating book", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get book by ID
     */
    public ServiceResult<Book> getBookById(int bookId) {
        try {
            Book book = bookDAO.getBookById(bookId);
            
            if (book == null) {
                return new ServiceResult<>(false, "Book not found", null);
            }
            
            return new ServiceResult<>(true, "Book retrieved successfully", book);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting book by ID", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get all books
     */
    public ServiceResult<List<Book>> getAllBooks() {
        try {
            List<Book> books = bookDAO.getAllBooks();
            return new ServiceResult<>(true, "Books retrieved successfully", books);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all books", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Search books
     */
    public ServiceResult<List<Book>> searchBooks(String searchTerm) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return new ServiceResult<>(false, "Search term is required", null);
            }
            
            List<Book> books = bookDAO.searchBooks(searchTerm.trim());
            return new ServiceResult<>(true, "Search completed successfully", books);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching books", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get books by category
     */
    public ServiceResult<List<Book>> getBooksByCategory(int categoryId) {
        try {
            List<Book> books = bookDAO.getBooksByCategory(categoryId);
            return new ServiceResult<>(true, "Books retrieved successfully", books);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting books by category", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Update book
     */
    public ServiceResult<Book> updateBook(int bookId, String isbn, String title, String author,
                                        int categoryId, String publisher, int publicationYear,
                                        BigDecimal price, int stockQuantity, String description) {
        try {
            // Get existing book
            Book existingBook = bookDAO.getBookById(bookId);
            if (existingBook == null) {
                return new ServiceResult<>(false, "Book not found", null);
            }
            
            // Validate input parameters
            if (isbn == null || isbn.trim().isEmpty()) {
                return new ServiceResult<>(false, "ISBN is required", null);
            }
            
            if (title == null || title.trim().isEmpty()) {
                return new ServiceResult<>(false, "Title is required", null);
            }
            
            if (author == null || author.trim().isEmpty()) {
                return new ServiceResult<>(false, "Author is required", null);
            }
            
            if (publisher == null || publisher.trim().isEmpty()) {
                return new ServiceResult<>(false, "Publisher is required", null);
            }
            
            if (publicationYear < 1900 || publicationYear > 2024) {
                return new ServiceResult<>(false, "Publication year must be between 1900 and 2024", null);
            }
            
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                return new ServiceResult<>(false, "Price must be greater than zero", null);
            }
            
            if (stockQuantity < 0) {
                return new ServiceResult<>(false, "Stock quantity cannot be negative", null);
            }
            
            // Check if ISBN exists for other books
            Book bookWithIsbn = bookDAO.getBookById(bookId);
            if (bookWithIsbn != null && !bookWithIsbn.getIsbn().equals(isbn.trim()) && bookDAO.isbnExists(isbn.trim())) {
                return new ServiceResult<>(false, "ISBN already exists", null);
            }
            
            // Create updated book object
            Book updatedBook = new Book.Builder()
                    .bookId(bookId)
                    .isbn(isbn.trim())
                    .title(title.trim())
                    .author(author.trim())
                    .categoryId(categoryId)
                    .publisher(publisher.trim())
                    .publicationYear(publicationYear)
                    .price(price)
                    .stockQuantity(stockQuantity)
                    .description(description != null ? description.trim() : "")
                    .createdAt(existingBook.getCreatedAt())
                    .updatedAt(existingBook.getUpdatedAt())
                    .build();
            
            // Update in database
            boolean success = bookDAO.updateBook(updatedBook);
            
            if (success) {
                return new ServiceResult<>(true, "Book updated successfully", updatedBook);
            } else {
                return new ServiceResult<>(false, "Failed to update book", null);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating book", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Update book stock quantity
     */
    public ServiceResult<Boolean> updateStockQuantity(int bookId, int newQuantity) {
        try {
            // Validate quantity
            if (newQuantity < 0) {
                return new ServiceResult<>(false, "Stock quantity cannot be negative", false);
            }
            
            // Check if book exists
            Book book = bookDAO.getBookById(bookId);
            if (book == null) {
                return new ServiceResult<>(false, "Book not found", false);
            }
            
            // Update stock quantity
            boolean success = bookDAO.updateStockQuantity(bookId, newQuantity);
            
            if (success) {
                return new ServiceResult<>(true, "Stock quantity updated successfully", true);
            } else {
                return new ServiceResult<>(false, "Failed to update stock quantity", false);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating stock quantity", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
    
    /**
     * Delete book
     */
    public ServiceResult<Boolean> deleteBook(int bookId) {
        try {
            // Check if book exists
            Book book = bookDAO.getBookById(bookId);
            if (book == null) {
                return new ServiceResult<>(false, "Book not found", false);
            }
            
            // Delete book
            boolean success = bookDAO.deleteBook(bookId);
            
            if (success) {
                return new ServiceResult<>(true, "Book deleted successfully", true);
            } else {
                return new ServiceResult<>(false, "Failed to delete book", false);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting book", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
    
    /**
     * Get books with low stock
     */
    public ServiceResult<List<Book>> getBooksWithLowStock() {
        try {
            List<Book> books = bookDAO.getBooksWithLowStock();
            return new ServiceResult<>(true, "Low stock books retrieved successfully", books);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting books with low stock", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Check if book is in stock
     */
    public ServiceResult<Boolean> isBookInStock(int bookId, int quantity) {
        try {
            Book book = bookDAO.getBookById(bookId);
            
            if (book == null) {
                return new ServiceResult<>(false, "Book not found", false);
            }
            
            boolean inStock = book.getStockQuantity() >= quantity;
            return new ServiceResult<>(true, "Stock check completed", inStock);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking book stock", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
} 