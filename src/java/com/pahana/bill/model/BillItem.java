package com.pahana.bill.model;

import java.math.BigDecimal;

/**
 * BillItem Model Class
 * Represents individual items in a bill
 */
public class BillItem {
    private int itemId;
    private int billId;
    private int bookId;
    private String bookTitle;
    private String bookIsbn;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    
    // Default constructor
    public BillItem() {}
    
    // Parameterized constructor
    public BillItem(int bookId, String bookTitle, String bookIsbn, int quantity, 
                   BigDecimal unitPrice, BigDecimal discountPercentage) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discountPercentage = discountPercentage;
        calculatePrices();
    }
    
    // Calculate prices based on quantity, unit price and discount
    private void calculatePrices() {
        if (unitPrice != null && quantity > 0) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
            if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
                this.discountAmount = totalPrice.multiply(discountPercentage)
                                               .divide(BigDecimal.valueOf(100));
                this.totalPrice = totalPrice.subtract(discountAmount);
            } else {
                this.discountAmount = BigDecimal.ZERO;
            }
        }
    }
    
    // Getters and Setters
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    
    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
        calculatePrices();
    }
    
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { 
        this.unitPrice = unitPrice; 
        calculatePrices();
    }
    
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    
    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { 
        this.discountPercentage = discountPercentage; 
        calculatePrices();
    }
    
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    
    @Override
    public String toString() {
        return "BillItem{" +
                "itemId=" + itemId +
                ", billId=" + billId +
                ", bookId=" + bookId +
                ", bookTitle='" + bookTitle + '\'' +
                ", bookIsbn='" + bookIsbn + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                ", discountPercentage=" + discountPercentage +
                ", discountAmount=" + discountAmount +
                '}';
    }
}
