package com.pahana.bill.service;

import com.pahana.bill.model.Bill;
import com.pahana.bill.model.BillItem;
import com.pahana.bill.model.Book;
import com.pahana.bill.model.Customer;
import com.pahana.bill.dao.BookDAO;
import com.pahana.bill.dao.CustomerDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Bill Service Class
 * Handles billing business logic and calculations
 */
public class BillService {
    private static final Logger LOGGER = Logger.getLogger(BillService.class.getName());
    private static final BigDecimal TAX_RATE = new BigDecimal("15.00"); // 15% tax
    private static final BigDecimal MAX_DISCOUNT_PERCENTAGE = new BigDecimal("25.00"); // 25% max discount
    
    private final BookDAO bookDAO;
    private final CustomerDAO customerDAO;
    
    public BillService() {
        this.bookDAO = new BookDAO();
        this.customerDAO = new CustomerDAO();
    }
    
    /**
     * Create a new bill
     */
    public ServiceResult<Bill> createBill(int customerId, List<BillItem> items, 
                                        String paymentMethod, BigDecimal discountPercentage) {
        try {
            // Validate customer
            if (!customerDAO.customerExists(customerId)) {
                return new ServiceResult<>(false, "Customer not found", null);
            }
            
            // Validate items
            if (items == null || items.isEmpty()) {
                return new ServiceResult<>(false, "Bill must contain at least one item", null);
            }
            
            // Validate and process items
            ServiceResult<List<BillItem>> validatedItems = validateAndProcessItems(items);
            if (!validatedItems.isSuccess()) {
                return new ServiceResult<>(false, validatedItems.getMessage(), null);
            }
            
            // Calculate bill totals
            Bill bill = calculateBillTotals(customerId, validatedItems.getData(), 
                                          paymentMethod, discountPercentage);
            
            // Update book stock
            updateBookStock(items);
            
            return new ServiceResult<>(true, "Bill created successfully", bill);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating bill", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Validate and process bill items
     */
    private ServiceResult<List<BillItem>> validateAndProcessItems(List<BillItem> items) {
        List<BillItem> validatedItems = new ArrayList<>();
        
        for (BillItem item : items) {
            // Check if book exists and has sufficient stock
            Book book = bookDAO.getBookById(item.getBookId());
            if (book == null) {
                return new ServiceResult<>(false, "Book not found: " + item.getBookTitle(), null);
            }
            
            if (book.getStockQuantity() < item.getQuantity()) {
                return new ServiceResult<>(false, 
                    "Insufficient stock for " + book.getTitle() + 
                    ". Available: " + book.getStockQuantity() + 
                    ", Requested: " + item.getQuantity(), null);
            }
            
            // Set book details
            item.setBookTitle(book.getTitle());
            item.setBookIsbn(book.getIsbn());
            item.setUnitPrice(book.getPrice());
            
            validatedItems.add(item);
        }
        
        return new ServiceResult<>(true, "Items validated successfully", validatedItems);
    }
    
    /**
     * Calculate bill totals
     */
    private Bill calculateBillTotals(int customerId, List<BillItem> items, 
                                   String paymentMethod, BigDecimal discountPercentage) {
        // Get customer details
        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }
        String customerName = customer.getFirstName() + " " + customer.getLastName();
        String customerEmail = customer.getEmail();
        
        // Calculate subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        for (BillItem item : items) {
            subtotal = subtotal.add(item.getTotalPrice());
        }
        
        // Apply discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            if (discountPercentage.compareTo(MAX_DISCOUNT_PERCENTAGE) > 0) {
                discountPercentage = MAX_DISCOUNT_PERCENTAGE;
            }
            discountAmount = subtotal.multiply(discountPercentage)
                                   .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        
        // Calculate tax on discounted amount
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE)
                                          .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        // Calculate total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);
        
        // Create bill
        return new Bill.Builder()
                .customerId(customerId)
                .customerName(customerName)
                .customerEmail(customerEmail)
                .items(items)
                .subtotal(subtotal)
                .taxAmount(taxAmount)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .paymentMethod(paymentMethod)
                .billStatus("PENDING")
                .dueDate(LocalDateTime.now().plusDays(30))
                .build();
    }
    
    /**
     * Update book stock after purchase
     */
    private void updateBookStock(List<BillItem> items) {
        for (BillItem item : items) {
            Book book = bookDAO.getBookById(item.getBookId());
            if (book != null) {
                int newStock = book.getStockQuantity() - item.getQuantity();
                bookDAO.updateBookStock(item.getBookId(), newStock);
            }
        }
    }
    
    /**
     * Get bill by ID
     */
    public ServiceResult<Bill> getBillById(int billId) {
        try {
            // This would typically call a BillDAO
            // For now, return a mock result
            return new ServiceResult<>(false, "Bill retrieval not implemented yet", null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving bill", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get bills by customer ID
     */
    public ServiceResult<List<Bill>> getBillsByCustomer(int customerId) {
        try {
            // This would typically call a BillDAO
            // For now, return a mock result
            return new ServiceResult<>(false, "Customer bills retrieval not implemented yet", null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving customer bills", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Update bill status
     */
    public ServiceResult<Boolean> updateBillStatus(int billId, String newStatus) {
        try {
            // This would typically call a BillDAO
            // For now, return a mock result
            return new ServiceResult<>(false, "Bill status update not implemented yet", false);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating bill status", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
}
