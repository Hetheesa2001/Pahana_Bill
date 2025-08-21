package com.pahana.bill.model;

import java.time.LocalDateTime;

/**
 * Customer Model Class with Builder Pattern
 * Represents customer entity with proper encapsulation
 */
public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Private constructor for Builder pattern
    private Customer() {}
    
    // Getters
    public int getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public boolean isActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    // Builder class
    public static class Builder {
        private Customer customer;
        
        public Builder() {
            customer = new Customer();
        }
        
        public Builder customerId(int customerId) {
            customer.customerId = customerId;
            return this;
        }
        
        public Builder firstName(String firstName) {
            customer.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            customer.lastName = lastName;
            return this;
        }
        
        public Builder email(String email) {
            customer.email = email;
            return this;
        }
        
        public Builder phone(String phone) {
            customer.phone = phone;
            return this;
        }
        
        public Builder address(String address) {
            customer.address = address;
            return this;
        }
        
        public Builder isActive(boolean isActive) {
            customer.isActive = isActive;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            customer.createdAt = createdAt;
            return this;
        }
        
        public Builder updatedAt(LocalDateTime updatedAt) {
            customer.updatedAt = updatedAt;
            return this;
        }
        
        public Customer build() {
            return customer;
        }
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
} 