package com.pahana.bill.controller;

import com.pahana.bill.service.BookService;
import com.pahana.bill.service.ServiceResult;
import com.pahana.bill.model.Book;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Book Controller using MVC Pattern with @WebServlet annotation
 * Handles HTTP requests for book operations
 * 
 * URL Mappings:
 * - GET /api/books - Get all books
 * - GET /api/books/{id} - Get book by ID
 * - GET /api/books/search?q={query} - Search books
 * - GET /api/books/low-stock - Get books with low stock
 * - GET /api/books/category/{categoryId} - Get books by category
 * - POST /api/books - Create new book
 * - PUT /api/books/{id} - Update book
 * - DELETE /api/books/{id} - Delete book
 */
@WebServlet(
    name = "BookController",
    urlPatterns = { "/api/books/*" },
    loadOnStartup = 1
)
public class BookController extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(BookController.class.getName());
    private final BookService bookService;
    
    public BookController() {
        this.bookService = new BookService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all books
                ServiceResult<List<Book>> result = bookService.getAllBooks();
                sendJsonResponse(out, result);
            } else {
                String[] pathParts = pathInfo.split("/");
                if (pathParts.length == 2) {
                    if (pathParts[1].equals("search")) {
                        // Search books
                        String searchTerm = request.getParameter("q");
                        if (searchTerm == null || searchTerm.trim().isEmpty()) {
                            sendErrorResponse(out, "Search term is required");
                            return;
                        }
                        ServiceResult<List<Book>> result = bookService.searchBooks(searchTerm);
                        sendJsonResponse(out, result);
                    } else if (pathParts[1].equals("low-stock")) {
                        // Get books with low stock
                        ServiceResult<List<Book>> result = bookService.getBooksWithLowStock();
                        sendJsonResponse(out, result);
                    } else {
                        // Get book by ID
                        try {
                            int bookId = Integer.parseInt(pathParts[1]);
                            ServiceResult<Book> result = bookService.getBookById(bookId);
                            sendJsonResponse(out, result);
                        } catch (NumberFormatException e) {
                            sendErrorResponse(out, "Invalid book ID format");
                        }
                    }
                } else if (pathParts.length == 3 && pathParts[1].equals("category")) {
                    // Get books by category
                    try {
                        int categoryId = Integer.parseInt(pathParts[2]);
                        ServiceResult<List<Book>> result = bookService.getBooksByCategory(categoryId);
                        sendJsonResponse(out, result);
                    } catch (NumberFormatException e) {
                        sendErrorResponse(out, "Invalid category ID format");
                    }
                } else {
                    sendErrorResponse(out, "Invalid request path");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BookController GET", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Create new book
                String isbn = request.getParameter("isbn");
                String title = request.getParameter("title");
                String author = request.getParameter("author");
                String categoryIdStr = request.getParameter("categoryId");
                String publisher = request.getParameter("publisher");
                String publicationYearStr = request.getParameter("publicationYear");
                String priceStr = request.getParameter("price");
                String stockQuantityStr = request.getParameter("stockQuantity");
                String description = request.getParameter("description");
                
                // Parse parameters
                int categoryId = 1; // Default category
                if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
                    categoryId = Integer.parseInt(categoryIdStr);
                }
                
                int publicationYear = 2024; // Default year
                if (publicationYearStr != null && !publicationYearStr.trim().isEmpty()) {
                    publicationYear = Integer.parseInt(publicationYearStr);
                }
                
                BigDecimal price = BigDecimal.ZERO;
                if (priceStr != null && !priceStr.trim().isEmpty()) {
                    price = new BigDecimal(priceStr);
                }
                
                int stockQuantity = 0;
                if (stockQuantityStr != null && !stockQuantityStr.trim().isEmpty()) {
                    stockQuantity = Integer.parseInt(stockQuantityStr);
                }
                
                ServiceResult<Book> result = bookService.createBook(isbn, title, author, 
                                                                 categoryId, publisher, publicationYear, 
                                                                 price, stockQuantity, description);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid numeric parameter");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BookController POST", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo != null && pathInfo.split("/").length == 2) {
                // Update book
                String[] pathParts = pathInfo.split("/");
                int bookId = Integer.parseInt(pathParts[1]);
                
                String isbn = request.getParameter("isbn");
                String title = request.getParameter("title");
                String author = request.getParameter("author");
                String categoryIdStr = request.getParameter("categoryId");
                String publisher = request.getParameter("publisher");
                String publicationYearStr = request.getParameter("publicationYear");
                String priceStr = request.getParameter("price");
                String stockQuantityStr = request.getParameter("stockQuantity");
                String description = request.getParameter("description");
                
                // Parse parameters
                int categoryId = 1;
                if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
                    categoryId = Integer.parseInt(categoryIdStr);
                }
                
                int publicationYear = 2024;
                if (publicationYearStr != null && !publicationYearStr.trim().isEmpty()) {
                    publicationYear = Integer.parseInt(publicationYearStr);
                }
                
                BigDecimal price = BigDecimal.ZERO;
                if (priceStr != null && !priceStr.trim().isEmpty()) {
                    price = new BigDecimal(priceStr);
                }
                
                int stockQuantity = 0;
                if (stockQuantityStr != null && !stockQuantityStr.trim().isEmpty()) {
                    stockQuantity = Integer.parseInt(stockQuantityStr);
                }
                
                ServiceResult<Book> result = bookService.updateBook(bookId, isbn, title, author,
                                                                 categoryId, publisher, publicationYear,
                                                                 price, stockQuantity, description);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid numeric parameter");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BookController PUT", e);
            sendErrorResponse(out, "System error occurred");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo != null && pathInfo.split("/").length == 2) {
                // Delete book
                String[] pathParts = pathInfo.split("/");
                int bookId = Integer.parseInt(pathParts[1]);
                
                ServiceResult<Boolean> result = bookService.deleteBook(bookId);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid book ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in BookController DELETE", e);
            sendErrorResponse(out, "System error occurred");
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
        if (obj instanceof Book) {
            Book book = (Book) obj;
            return "{" +
                    "\"bookId\":" + book.getBookId() + "," +
                    "\"isbn\":\"" + escapeJson(book.getIsbn()) + "\"," +
                    "\"title\":\"" + escapeJson(book.getTitle()) + "\"," +
                    "\"author\":\"" + escapeJson(book.getAuthor()) + "\"," +
                    "\"categoryId\":" + book.getCategoryId() + "," +
                    "\"categoryName\":\"" + escapeJson(book.getCategoryName()) + "\"," +
                    "\"publisher\":\"" + escapeJson(book.getPublisher()) + "\"," +
                    "\"publicationYear\":" + book.getPublicationYear() + "," +
                    "\"price\":" + book.getPrice() + "," +
                    "\"stockQuantity\":" + book.getStockQuantity() + "," +
                    "\"description\":\"" + escapeJson(book.getDescription()) + "\"" +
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