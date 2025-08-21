package com.pahana.bill.controller;

import com.pahana.bill.service.CustomerService;
import com.pahana.bill.service.ServiceResult;
import com.pahana.bill.model.Customer;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Customer Controller implementing Presentation Tier
 * Handles HTTP requests for customer-related operations
 */
public class CustomerController extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(CustomerController.class.getName());
    private final CustomerService customerService;
    
    public CustomerController() {
        this.customerService = new CustomerService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/customer/ - Get all customers
                ServiceResult<List<Customer>> result = customerService.getAllCustomers();
                sendJsonResponse(out, result);
                
            } else if (pathInfo.matches("/\\d+")) {
                // GET /api/customer/{id} - Get customer by ID
                int customerId = Integer.parseInt(pathInfo.substring(1));
                ServiceResult<Customer> result = customerService.getCustomerById(customerId);
                sendJsonResponse(out, result);
                
            } else if (pathInfo.equals("/search")) {
                // GET /api/customer/search?q=term - Search customers
                String searchTerm = request.getParameter("q");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    ServiceResult<List<Customer>> result = customerService.searchCustomers(searchTerm);
                    sendJsonResponse(out, result);
                } else {
                    sendErrorResponse(out, "Search term is required");
                }
                
            } else if (pathInfo.equals("/count")) {
                // GET /api/customer/count - Get customer count
                ServiceResult<Integer> result = customerService.getCustomerCount();
                sendJsonResponse(out, result);
                
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendErrorResponse(out, "Endpoint not found");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendErrorResponse(out, "Invalid customer ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in customer GET request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendErrorResponse(out, "Internal server error");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // POST /api/customer/ - Create new customer
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                String address = request.getParameter("address");
                
                ServiceResult<Customer> result = customerService.createCustomer(firstName, lastName, email, phone, address);
                
                if (result.isSuccess()) {
                    response.setStatus(HttpServletResponse.SC_CREATED);
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                }
                
                sendJsonResponse(out, result);
                
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendErrorResponse(out, "Endpoint not found");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in customer POST request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendErrorResponse(out, "Internal server error");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // PUT /api/customer/{id} - Update customer
                int customerId = Integer.parseInt(pathInfo.substring(1));
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                String address = request.getParameter("address");
                
                ServiceResult<Customer> result = customerService.updateCustomer(customerId, firstName, lastName, email, phone, address);
                
                if (!result.isSuccess()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                }
                
                sendJsonResponse(out, result);
                
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendErrorResponse(out, "Endpoint not found");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendErrorResponse(out, "Invalid customer ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in customer PUT request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendErrorResponse(out, "Internal server error");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // DELETE /api/customer/{id} - Delete customer
                int customerId = Integer.parseInt(pathInfo.substring(1));
                
                ServiceResult<Boolean> result = customerService.deleteCustomer(customerId);
                
                if (!result.isSuccess()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                }
                
                sendJsonResponse(out, result);
                
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendErrorResponse(out, "Endpoint not found");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendErrorResponse(out, "Invalid customer ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in customer DELETE request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendErrorResponse(out, "Internal server error");
        }
    }
    
    /**
     * Send JSON response
     */
    private void sendJsonResponse(PrintWriter out, ServiceResult<?> result) {
        out.println("{");
        out.println("  \"success\": " + result.isSuccess() + ",");
        out.println("  \"message\": \"" + escapeJson(result.getMessage()) + "\",");
        out.println("  \"data\": " + convertObjectToJson(result.getData()));
        out.println("}");
    }
    
    /**
     * Send success response
     */
    private void sendSuccessResponse(PrintWriter out, String message) {
        out.println("{");
        out.println("  \"success\": true,");
        out.println("  \"message\": \"" + escapeJson(message) + "\",");
        out.println("  \"data\": null");
        out.println("}");
    }
    
    /**
     * Send error response
     */
    private void sendErrorResponse(PrintWriter out, String message) {
        out.println("{");
        out.println("  \"success\": false,");
        out.println("  \"message\": \"" + escapeJson(message) + "\",");
        out.println("  \"data\": null");
        out.println("}");
    }
    
    /**
     * Escape JSON string
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                 .replace("\"", "\\\"")
                 .replace("\n", "\\n")
                 .replace("\r", "\\r")
                 .replace("\t", "\\t");
    }
    
    /**
     * Convert object to JSON
     */
    private String convertObjectToJson(Object obj) {
        if (obj == null) return "null";
        
        if (obj instanceof List) {
            return convertListToJson((List<?>) obj);
        } else if (obj instanceof Customer) {
            return convertCustomerToJson((Customer) obj);
        } else {
            return "\"" + escapeJson(obj.toString()) + "\"";
        }
    }
    
    /**
     * Convert Customer to JSON
     */
    private String convertCustomerToJson(Customer customer) {
        return "{" +
                "\"customerId\":" + customer.getCustomerId() + "," +
                "\"firstName\":\"" + escapeJson(customer.getFirstName()) + "\"," +
                "\"lastName\":\"" + escapeJson(customer.getLastName()) + "\"," +
                "\"email\":\"" + escapeJson(customer.getEmail()) + "\"," +
                "\"phone\":\"" + escapeJson(customer.getPhone()) + "\"," +
                "\"address\":\"" + escapeJson(customer.getAddress()) + "\"," +
                "\"isActive\":" + customer.isActive() + "," +
                "\"fullName\":\"" + escapeJson(customer.getFullName()) + "\"" +
                "}";
    }
    
    /**
     * Convert List to JSON
     */
    private String convertListToJson(List<?> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) json.append(",");
            json.append(convertObjectToJson(list.get(i)));
        }
        json.append("]");
        return json.toString();
    }
} 