package com.pahana.bill.controller;

import com.pahana.bill.service.BillService;
import com.pahana.bill.service.ServiceResult;
import com.pahana.bill.model.Bill;
import com.pahana.bill.model.BillItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Bill Controller using @WebServlet annotation
 * Handles HTTP requests for billing operations
 * 
 * URL Mappings:
 * - POST /api/bills - Create new bill
 * - GET /api/bills/{id} - Get bill by ID
 * - GET /api/bills/customer?id={customerId} - Get bills by customer
 * - PUT /api/bills/{id} - Update bill status
 */
@WebServlet(
    name = "BillController",
    urlPatterns = {
        "/api/bills/*",
        "/api/bills"
    },
    loadOnStartup = 1
)
public class BillController extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(BillController.class.getName());
    private final BillService billService;
    
    public BillController() {
        this.billService = new BillService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all bills (not implemented yet)
                sendErrorResponse(out, "Get all bills not implemented yet");
            } else {
                String[] pathParts = pathInfo.split("/");
                if (pathParts.length == 2) {
                    if (pathParts[1].equals("customer")) {
                        // Get bills by customer ID
                        String customerIdStr = request.getParameter("id");
                        if (customerIdStr == null || customerIdStr.trim().isEmpty()) {
                            sendErrorResponse(out, "Customer ID is required");
                            return;
                        }
                        try {
                            int customerId = Integer.parseInt(customerIdStr);
                            ServiceResult<List<Bill>> result = billService.getBillsByCustomer(customerId);
                            sendJsonResponse(out, result);
                        } catch (NumberFormatException e) {
                            sendErrorResponse(out, "Invalid customer ID format");
                        }
                    } else {
                        // Get bill by ID
                        try {
                            int billId = Integer.parseInt(pathParts[1]);
                            ServiceResult<Bill> result = billService.getBillById(billId);
                            sendJsonResponse(out, result);
                        } catch (NumberFormatException e) {
                            sendErrorResponse(out, "Invalid bill ID format");
                        }
                    }
                } else {
                    sendErrorResponse(out, "Invalid request path");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BillController GET", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Create new bill
                String customerIdStr = request.getParameter("customerId");
                String itemsJson = request.getParameter("items");
                String paymentMethod = request.getParameter("paymentMethod");
                String discountPercentageStr = request.getParameter("discountPercentage");
                
                // Validate required parameters
                if (customerIdStr == null || customerIdStr.trim().isEmpty()) {
                    sendErrorResponse(out, "Customer ID is required");
                    return;
                }
                
                if (itemsJson == null || itemsJson.trim().isEmpty()) {
                    sendErrorResponse(out, "Items are required");
                    return;
                }
                
                // Parse parameters
                int customerId = Integer.parseInt(customerIdStr);
                
                BigDecimal discountPercentage = BigDecimal.ZERO;
                if (discountPercentageStr != null && !discountPercentageStr.trim().isEmpty()) {
                    discountPercentage = new BigDecimal(discountPercentageStr);
                }
                
                // Parse items JSON
                List<BillItem> items = parseItemsJson(itemsJson);
                if (items == null || items.isEmpty()) {
                    sendErrorResponse(out, "Invalid items data");
                    return;
                }
                
                // Create bill
                ServiceResult<Bill> result = billService.createBill(customerId, items, 
                                                                paymentMethod, discountPercentage);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid numeric parameter");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BillController POST", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo != null && pathInfo.split("/").length == 2) {
                // Update bill status
                String[] pathParts = pathInfo.split("/");
                int billId = Integer.parseInt(pathParts[1]);
                
                String newStatus = request.getParameter("status");
                if (newStatus == null || newStatus.trim().isEmpty()) {
                    sendErrorResponse(out, "New status is required");
                    return;
                }
                
                ServiceResult<Boolean> result = billService.updateBillStatus(billId, newStatus);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid bill ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BillController PUT", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Handle CORS preflight requests
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    /**
     * Parse items JSON string to List<BillItem>
     * This is a simplified parser - in production, use a proper JSON library
     */
    private List<BillItem> parseItemsJson(String itemsJson) {
        List<BillItem> items = new ArrayList<>();
        try {
            // Simple parsing for demo purposes
            // In production, use a proper JSON parser like Jackson or Gson
            
            // Remove brackets and split by comma
            String cleanJson = itemsJson.replaceAll("[\\[\\]{}]", "");
            String[] itemStrings = cleanJson.split(",");
            
            for (String itemStr : itemStrings) {
                if (itemStr.trim().isEmpty()) continue;
                
                // Parse individual item (simplified)
                // Format: "bookId:1,title:Book Title,quantity:2,price:29.99"
                String[] pairs = itemStr.split(",");
                int bookId = 0;
                String title = "";
                int quantity = 1;
                BigDecimal price = BigDecimal.ZERO;
                
                for (String pair : pairs) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim();
                        String value = keyValue[1].trim();
                        
                        switch (key) {
                            case "bookId":
                                bookId = Integer.parseInt(value);
                                break;
                            case "title":
                                title = value;
                                break;
                            case "quantity":
                                quantity = Integer.parseInt(value);
                                break;
                            case "price":
                                price = new BigDecimal(value);
                                break;
                        }
                    }
                }
                
                if (bookId > 0 && !title.isEmpty()) {
                    BillItem item = new BillItem(bookId, title, "", quantity, price, BigDecimal.ZERO);
                    items.add(item);
                }
            }
            
            return items;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error parsing items JSON: " + itemsJson, e);
            return null;
        }
    }
    
    /**
     * Send JSON response
     */
    private void sendJsonResponse(PrintWriter out, ServiceResult<?> result) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":").append(result.isSuccess()).append(",");
        json.append("\"message\":\"").append(escapeJson(result.getMessage())).append("\"");
        
        if (result.getData() != null) {
            json.append(",\"data\":");
            if (result.getData() instanceof List) {
                json.append(convertListToJson((List<?>) result.getData()));
            } else {
                json.append(convertObjectToJson(result.getData()));
            }
        }
        
        json.append("}");
        out.write(json.toString());
    }
    
    /**
     * Send error response
     */
    private void sendErrorResponse(PrintWriter out, String message) {
        String json = "{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}";
        out.write(json);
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
        if (obj instanceof Bill) {
            Bill bill = (Bill) obj;
            return "{" +
                    "\"billId\":" + bill.getBillId() + "," +
                    "\"customerId\":" + bill.getCustomerId() + "," +
                    "\"customerName\":\"" + escapeJson(bill.getCustomerName()) + "\"," +
                    "\"totalAmount\":" + bill.getTotalAmount() + "," +
                    "\"billStatus\":\"" + escapeJson(bill.getBillStatus()) + "\"" +
                    "}";
        }
        return "null";
    }
    
    /**
     * Convert list to JSON
     */
    private String convertListToJson(List<?> list) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) json.append(",");
            json.append(convertObjectToJson(list.get(i)));
        }
        json.append("]");
        return json.toString();
    }
}
