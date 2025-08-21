package com.pahana.bill.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Bill Model Class with Builder Pattern
 * Represents bill entity with proper encapsulation
 */
public class Bill {
    private int billId;
    private int customerId;
    private String customerName;
    private String customerEmail;
    private List<BillItem> items;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String billStatus; // PENDING, PAID, CANCELLED
    private LocalDateTime billDate;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Private constructor for Builder pattern
    private Bill() {
        this.items = new ArrayList<>();
        this.billDate = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters
    public int getBillId() { return billId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public List<BillItem> getItems() { return new ArrayList<>(items); }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getBillStatus() { return billStatus; }
    public LocalDateTime getBillDate() { return billDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    // Builder class
    public static class Builder {
        private Bill bill;
        
        public Builder() {
            bill = new Bill();
        }
        
        public Builder billId(int billId) {
            bill.billId = billId;
            return this;
        }
        
        public Builder customerId(int customerId) {
            bill.customerId = customerId;
            return this;
        }
        
        public Builder customerName(String customerName) {
            bill.customerName = customerName;
            return this;
        }
        
        public Builder customerEmail(String customerEmail) {
            bill.customerEmail = customerEmail;
            return this;
        }
        
        public Builder items(List<BillItem> items) {
            bill.items = new ArrayList<>(items);
            return this;
        }
        
        public Builder addItem(BillItem item) {
            bill.items.add(item);
            return this;
        }
        
        public Builder subtotal(BigDecimal subtotal) {
            bill.subtotal = subtotal;
            return this;
        }
        
        public Builder taxAmount(BigDecimal taxAmount) {
            bill.taxAmount = taxAmount;
            return this;
        }
        
        public Builder discountAmount(BigDecimal discountAmount) {
            bill.discountAmount = discountAmount;
            return this;
        }
        
        public Builder totalAmount(BigDecimal totalAmount) {
            bill.totalAmount = totalAmount;
            return this;
        }
        
        public Builder paymentMethod(String paymentMethod) {
            bill.paymentMethod = paymentMethod;
            return this;
        }
        
        public Builder billStatus(String billStatus) {
            bill.billStatus = billStatus;
            return this;
        }
        
        public Builder billDate(LocalDateTime billDate) {
            bill.billDate = billDate;
            return this;
        }
        
        public Builder dueDate(LocalDateTime dueDate) {
            bill.dueDate = dueDate;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            bill.createdAt = createdAt;
            return this;
        }
        
        public Builder updatedAt(LocalDateTime updatedAt) {
            bill.updatedAt = updatedAt;
            return this;
        }
        
        public Bill build() {
            return bill;
        }
    }
    
    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", items=" + items +
                ", subtotal=" + subtotal +
                ", taxAmount=" + taxAmount +
                ", discountAmount=" + discountAmount +
                ", totalAmount=" + totalAmount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", billStatus='" + billStatus + '\'' +
                ", billDate=" + billDate +
                ", dueDate=" + dueDate +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
