package com.pahana.bill.controller;

import com.pahana.bill.service.UserService;
import com.pahana.bill.service.ServiceResult;
import com.pahana.bill.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * User Controller using MVC Pattern
 * Handles HTTP requests for user operations
 */
public class UserController extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());
    private final UserService userService;
    
    public UserController() {
        this.userService = new UserService();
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
                // Get all users
                ServiceResult<List<User>> result = userService.getAllUsers();
                sendJsonResponse(out, result);
            } else {
                // Get user by ID
                String[] pathParts = pathInfo.split("/");
                if (pathParts.length == 2) {
                    try {
                        int userId = Integer.parseInt(pathParts[1]);
                        ServiceResult<User> result = userService.getUserById(userId);
                        sendJsonResponse(out, result);
                    } catch (NumberFormatException e) {
                        sendErrorResponse(out, "Invalid user ID format");
                    }
                } else {
                    sendErrorResponse(out, "Invalid request path");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in UserController GET", e);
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
                // Register new user
                String username = request.getParameter("username");
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                String roleIdStr = request.getParameter("roleId");
                
                int roleId = 2; // Default to user role
                if (roleIdStr != null && !roleIdStr.trim().isEmpty()) {
                    try {
                        roleId = Integer.parseInt(roleIdStr);
                    } catch (NumberFormatException e) {
                        sendErrorResponse(out, "Invalid role ID");
                        return;
                    }
                }
                
                ServiceResult<User> result = userService.registerUser(username, email, password, roleId);
                sendJsonResponse(out, result);
                
            } else if (pathInfo.equals("/login")) {
                // User login
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                
                ServiceResult<User> result = userService.authenticateUser(username, password);
                
                if (result.isSuccess()) {
                    // Create session
                    HttpSession session = request.getSession();
                    User user = result.getData();
                    session.setAttribute("userId", user.getUserId());
                    session.setAttribute("username", user.getUsername());
                    session.setAttribute("roleId", user.getRoleId());
                    session.setAttribute("roleName", user.getRoleName());
                }
                
                sendJsonResponse(out, result);
                
            } else if (pathInfo.equals("/logout")) {
                // User logout
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                sendSuccessResponse(out, "Logged out successfully");
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in UserController POST", e);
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
                // Update user
                String[] pathParts = pathInfo.split("/");
                int userId = Integer.parseInt(pathParts[1]);
                
                String username = request.getParameter("username");
                String email = request.getParameter("email");
                String roleIdStr = request.getParameter("roleId");
                String isActiveStr = request.getParameter("isActive");
                
                int roleId = 2;
                if (roleIdStr != null && !roleIdStr.trim().isEmpty()) {
                    roleId = Integer.parseInt(roleIdStr);
                }
                
                boolean isActive = true;
                if (isActiveStr != null && !isActiveStr.trim().isEmpty()) {
                    isActive = Boolean.parseBoolean(isActiveStr);
                }
                
                ServiceResult<User> result = userService.updateUser(userId, username, email, roleId, isActive);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid user ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in UserController PUT", e);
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
                // Delete user
                String[] pathParts = pathInfo.split("/");
                int userId = Integer.parseInt(pathParts[1]);
                
                ServiceResult<Boolean> result = userService.deleteUser(userId);
                sendJsonResponse(out, result);
                
            } else {
                sendErrorResponse(out, "Invalid request path");
            }
        } catch (NumberFormatException e) {
            sendErrorResponse(out, "Invalid user ID format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in UserController DELETE", e);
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
     * Send success response
     */
    private void sendSuccessResponse(PrintWriter out, String message) {
        String json = "{\"success\":true,\"message\":\"" + escapeJson(message) + "\"}";
        out.write(json);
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
        if (obj instanceof User) {
            User user = (User) obj;
            return "{" +
                    "\"userId\":" + user.getUserId() + "," +
                    "\"username\":\"" + escapeJson(user.getUsername()) + "\"," +
                    "\"email\":\"" + escapeJson(user.getEmail()) + "\"," +
                    "\"roleId\":" + user.getRoleId() + "," +
                    "\"roleName\":\"" + escapeJson(user.getRoleName()) + "\"," +
                    "\"isActive\":" + user.isActive() +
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