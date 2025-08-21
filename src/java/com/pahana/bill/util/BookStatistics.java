package com.pahana.bill.util;

/**
 * Book Statistics class for reporting and analytics
 * Demonstrates data transfer object pattern
 */
public class BookStatistics {
    private int totalBooks;
    private int activeBooks;
    private int outOfStockBooks;
    private int lowStockBooks;
    private double totalInventoryValue;
    private double averagePrice;
    private int totalCategories;
    private int totalPublishers;
    private String lastUpdated;
    
    public BookStatistics() {}
    
    public BookStatistics(int totalBooks, int activeBooks, int outOfStockBooks, 
                        int lowStockBooks, double totalInventoryValue, double averagePrice,
                        int totalCategories, int totalPublishers, String lastUpdated) {
        this.totalBooks = totalBooks;
        this.activeBooks = activeBooks;
        this.outOfStockBooks = outOfStockBooks;
        this.lowStockBooks = lowStockBooks;
        this.totalInventoryValue = totalInventoryValue;
        this.averagePrice = averagePrice;
        this.totalCategories = totalCategories;
        this.totalPublishers = totalPublishers;
        this.lastUpdated = lastUpdated;
    }
    
    // Getters and Setters
    public int getTotalBooks() { return totalBooks; }
    public void setTotalBooks(int totalBooks) { this.totalBooks = totalBooks; }
    
    public int getActiveBooks() { return activeBooks; }
    public void setActiveBooks(int activeBooks) { this.activeBooks = activeBooks; }
    
    public int getOutOfStockBooks() { return outOfStockBooks; }
    public void setOutOfStockBooks(int outOfStockBooks) { this.outOfStockBooks = outOfStockBooks; }
    
    public int getLowStockBooks() { return lowStockBooks; }
    public void setLowStockBooks(int lowStockBooks) { this.lowStockBooks = lowStockBooks; }
    
    public double getTotalInventoryValue() { return totalInventoryValue; }
    public void setTotalInventoryValue(double totalInventoryValue) { this.totalInventoryValue = totalInventoryValue; }
    
    public double getAveragePrice() { return averagePrice; }
    public void setAveragePrice(double averagePrice) { this.averagePrice = averagePrice; }
    
    public int getTotalCategories() { return totalCategories; }
    public void setTotalCategories(int totalCategories) { this.totalCategories = totalCategories; }
    
    public int getTotalPublishers() { return totalPublishers; }
    public void setTotalPublishers(int totalPublishers) { this.totalPublishers = totalPublishers; }
    
    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
} 