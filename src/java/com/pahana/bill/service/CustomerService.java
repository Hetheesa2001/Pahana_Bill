package com.pahana.bill.service;

import com.pahana.bill.dao.CustomerDAO;
import com.pahana.bill.model.Customer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Customer Service Layer implementing Business Logic
 * Handles customer-related business operations and validation
 */
public class CustomerService {
    private static final Logger LOGGER = Logger.getLogger(CustomerService.class.getName());
    private final CustomerDAO customerDAO;
    
    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }
    
    /**
     * Create a new customer with validation
     */
    public ServiceResult<Customer> createCustomer(String firstName, String lastName, String email, String phone, String address) {
        try {
            // Input validation
            if (firstName == null || firstName.trim().isEmpty()) {
                return ServiceResult.failure("First name is required");
            }
            
            if (lastName == null || lastName.trim().isEmpty()) {
                return ServiceResult.failure("Last name is required");
            }
            
            if (email == null || email.trim().isEmpty()) {
                return ServiceResult.failure("Email is required");
            }
            
            if (!isValidEmail(email)) {
                return ServiceResult.failure("Invalid email format");
            }
            
            if (customerDAO.emailExists(email)) {
                return ServiceResult.failure("Email already exists");
            }
            
            // Create customer object
            Customer customer = new Customer.Builder()
                    .firstName(firstName.trim())
                    .lastName(lastName.trim())
                    .email(email.trim().toLowerCase())
                    .phone(phone != null ? phone.trim() : "")
                    .address(address != null ? address.trim() : "")
                    .isActive(true)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            // Save to database
            if (customerDAO.createCustomer(customer)) {
                LOGGER.info("Customer created successfully: " + customer.getEmail());
                return ServiceResult.success("Customer created successfully", customer);
            } else {
                return ServiceResult.failure("Failed to create customer");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating customer", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Get customer by ID
     */
    public ServiceResult<Customer> getCustomerById(int customerId) {
        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer != null) {
                return ServiceResult.success("Customer retrieved successfully", customer);
            } else {
                return ServiceResult.failure("Customer not found");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting customer by ID: " + customerId, e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Get customer by email
     */
    public ServiceResult<Customer> getCustomerByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return ServiceResult.failure("Email is required");
            }
            
            Customer customer = customerDAO.getCustomerByEmail(email.trim().toLowerCase());
            if (customer != null) {
                return ServiceResult.success("Customer retrieved successfully", customer);
            } else {
                return ServiceResult.failure("Customer not found");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting customer by email: " + email, e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Get all customers
     */
    public ServiceResult<List<Customer>> getAllCustomers() {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            return ServiceResult.success("Customers retrieved successfully", customers);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all customers", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Search customers
     */
    public ServiceResult<List<Customer>> searchCustomers(String searchTerm) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return ServiceResult.failure("Search term is required");
            }
            
            List<Customer> customers = customerDAO.searchCustomers(searchTerm.trim());
            return ServiceResult.success("Search completed successfully", customers);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching customers", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Update customer
     */
    public ServiceResult<Customer> updateCustomer(int customerId, String firstName, String lastName, String email, String phone, String address) {
        try {
            // Get existing customer
            Customer existingCustomer = customerDAO.getCustomerById(customerId);
            if (existingCustomer == null) {
                return ServiceResult.failure("Customer not found");
            }
            
            // Input validation
            if (firstName == null || firstName.trim().isEmpty()) {
                return ServiceResult.failure("First name is required");
            }
            
            if (lastName == null || lastName.trim().isEmpty()) {
                return ServiceResult.failure("Last name is required");
            }
            
            if (email == null || email.trim().isEmpty()) {
                return ServiceResult.failure("Email is required");
            }
            
            if (!isValidEmail(email)) {
                return ServiceResult.failure("Invalid email format");
            }
            
            // Check if email exists for other customers
            Customer customerWithEmail = customerDAO.getCustomerByEmail(email.trim().toLowerCase());
            if (customerWithEmail != null && customerWithEmail.getCustomerId() != customerId) {
                return ServiceResult.failure("Email already exists");
            }
            
            // Update customer
            Customer updatedCustomer = new Customer.Builder()
                    .customerId(customerId)
                    .firstName(firstName.trim())
                    .lastName(lastName.trim())
                    .email(email.trim().toLowerCase())
                    .phone(phone != null ? phone.trim() : "")
                    .address(address != null ? address.trim() : "")
                    .isActive(existingCustomer.isActive())
                    .createdAt(existingCustomer.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            if (customerDAO.updateCustomer(updatedCustomer)) {
                LOGGER.info("Customer updated successfully: " + customerId);
                return ServiceResult.success("Customer updated successfully", updatedCustomer);
            } else {
                return ServiceResult.failure("Failed to update customer");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating customer", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Delete customer
     */
    public ServiceResult<Boolean> deleteCustomer(int customerId) {
        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                return ServiceResult.failure("Customer not found");
            }
            
            if (customerDAO.deleteCustomer(customerId)) {
                LOGGER.info("Customer deleted successfully: " + customerId);
                return ServiceResult.success("Customer deleted successfully", true);
            } else {
                return ServiceResult.failure("Failed to delete customer");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting customer", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Get customer count
     */
    public ServiceResult<Integer> getCustomerCount() {
        try {
            int count = customerDAO.getCustomerCount();
            return ServiceResult.success("Customer count retrieved successfully", count);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting customer count", e);
            return ServiceResult.failure("Internal server error");
        }
    }
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        if (email == null) return false;
        
        // Simple email validation
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }
} 