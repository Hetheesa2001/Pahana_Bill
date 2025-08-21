package com.pahana.bill.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Book Model Class with Builder Pattern
 * Represents book entity with proper encapsulation
 */
public class Book {
    private int bookId;
    private String isbn;
    private String title;
    private String author;
    private int categoryId;
    private String categoryName;
    private String publisher;
    private int publicationYear;
    private BigDecimal price;
    private int stockQuantity;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Private constructor for Builder pattern
    private Book() {}
    
    // Getters
    public int getBookId() { return bookId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getPublisher() { return publisher; }
    public int getPublicationYear() { return publicationYear; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    // Builder class
    public static class Builder {
        private Book book;
        
        public Builder() {
            book = new Book();
        }
        
        public Builder bookId(int bookId) {
            book.bookId = bookId;
            return this;
        }
        
        public Builder isbn(String isbn) {
            book.isbn = isbn;
            return this;
        }
        
        public Builder title(String title) {
            book.title = title;
            return this;
        }
        
        public Builder author(String author) {
            book.author = author;
            return this;
        }
        
        public Builder categoryId(int categoryId) {
            book.categoryId = categoryId;
            return this;
        }
        
        public Builder categoryName(String categoryName) {
            book.categoryName = categoryName;
            return this;
        }
        
        public Builder publisher(String publisher) {
            book.publisher = publisher;
            return this;
        }
        
        public Builder publicationYear(int publicationYear) {
            book.publicationYear = publicationYear;
            return this;
        }
        
        public Builder price(BigDecimal price) {
            book.price = price;
            return this;
        }
        
        public Builder stockQuantity(int stockQuantity) {
            book.stockQuantity = stockQuantity;
            return this;
        }
        
        public Builder description(String description) {
            book.description = description;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            book.createdAt = createdAt;
            return this;
        }
        
        public Builder updatedAt(LocalDateTime updatedAt) {
            book.updatedAt = updatedAt;
            return this;
        }
        
        public Book build() {
            return book;
        }
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "bookId=" + bookId +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", publisher='" + publisher + '\'' +
                ", publicationYear=" + publicationYear +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
} 