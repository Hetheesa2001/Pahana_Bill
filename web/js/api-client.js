/**
 * API Client for Pahana Bookshop Billing System
 * Provides methods to connect frontend pages to backend API endpoints
 */

class APIClient {
    constructor() {
        this.baseURL = '/api';
        this.authToken = localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
    }

    /**
     * Set authentication token
     */
    setAuthToken(token, rememberMe = false) {
        this.authToken = token;
        if (rememberMe) {
            localStorage.setItem('authToken', token);
        } else {
            sessionStorage.setItem('authToken', token);
        }
    }

    /**
     * Clear authentication token
     */
    clearAuthToken() {
        this.authToken = null;
        localStorage.removeItem('authToken');
        sessionStorage.removeItem('authToken');
    }

    /**
     * Make HTTP request with authentication
     */
    async makeRequest(endpoint, options = {}) {
        const url = this.baseURL + endpoint;
        
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                ...(this.authToken && { 'Authorization': `Bearer ${this.authToken}` })
            }
        };

        const requestOptions = {
            ...defaultOptions,
            ...options,
            headers: {
                ...defaultOptions.headers,
                ...options.headers
            }
        };

        try {
            const response = await fetch(url, requestOptions);
            
            if (!response.ok) {
                if (response.status === 401) {
                    this.clearAuthToken();
                    window.location.href = '/Login.html';
                    throw new Error('Authentication required');
                }
                
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || `HTTP ${response.status}: ${response.statusText}`);
            }

            return await response.json();
        } catch (error) {
            console.error('API Request Error:', error);
            throw error;
        }
    }

    // ==================== BOOK OPERATIONS ====================

    /**
     * Get all books
     */
    async getAllBooks() {
        return await this.makeRequest('/books');
    }

    /**
     * Get book by ID
     */
    async getBookById(bookId) {
        return await this.makeRequest(`/books/${bookId}`);
    }

    /**
     * Search books
     */
    async searchBooks(query) {
        return await this.makeRequest(`/books/search?q=${encodeURIComponent(query)}`);
    }

    /**
     * Get books by category
     */
    async getBooksByCategory(categoryId) {
        return await this.makeRequest(`/books/category/${categoryId}`);
    }

    /**
     * Get books with low stock
     */
    async getLowStockBooks() {
        return await this.makeRequest('/books/low-stock');
    }

    /**
     * Create new book
     */
    async createBook(bookData) {
        return await this.makeRequest('/books', {
            method: 'POST',
            body: JSON.stringify(bookData)
        });
    }

    /**
     * Update book
     */
    async updateBook(bookId, bookData) {
        return await this.makeRequest(`/books/${bookId}`, {
            method: 'PUT',
            body: JSON.stringify(bookData)
        });
    }

    /**
     * Delete book
     */
    async deleteBook(bookId) {
        return await this.makeRequest(`/books/${bookId}`, {
            method: 'DELETE'
        });
    }

    // ==================== CUSTOMER OPERATIONS ====================

    /**
     * Get all customers
     */
    async getAllCustomers() {
        return await this.makeRequest('/customers');
    }

    /**
     * Get customer by ID
     */
    async getCustomerById(customerId) {
        return await this.makeRequest(`/customers/${customerId}`);
    }

    /**
     * Search customers
     */
    async searchCustomers(query) {
        return await this.makeRequest(`/customers/search?q=${encodeURIComponent(query)}`);
    }

    /**
     * Create new customer
     */
    async createCustomer(customerData) {
        return await this.makeRequest('/customers', {
            method: 'POST',
            body: JSON.stringify(customerData)
        });
    }

    /**
     * Update customer
     */
    async updateCustomer(customerId, customerData) {
        return await this.makeRequest(`/customers/${customerId}`, {
            method: 'PUT',
            body: JSON.stringify(customerData)
        });
    }

    /**
     * Delete customer
     */
    async deleteCustomer(customerId) {
        return await this.makeRequest(`/customers/${customerId}`, {
            method: 'DELETE'
        });
    }

    // ==================== BILL OPERATIONS ====================

    /**
     * Get all bills
     */
    async getAllBills() {
        return await this.makeRequest('/bills');
    }

    /**
     * Get bill by ID
     */
    async getBillById(billId) {
        return await this.makeRequest(`/bills/${billId}`);
    }

    /**
     * Get bills by customer
     */
    async getBillsByCustomer(customerId) {
        return await this.makeRequest(`/bills/customer?id=${customerId}`);
    }

    /**
     * Create new bill
     */
    async createBill(billData) {
        return await this.makeRequest('/bills', {
            method: 'POST',
            body: JSON.stringify(billData)
        });
    }

    /**
     * Update bill status
     */
    async updateBillStatus(billId, newStatus) {
        return await this.makeRequest(`/bills/${billId}`, {
            method: 'PUT',
            body: JSON.stringify({ status: newStatus })
        });
    }

    /**
     * Delete bill
     */
    async deleteBill(billId) {
        return await this.makeRequest(`/bills/${billId}`, {
            method: 'DELETE'
        });
    }

    // ==================== USER OPERATIONS ====================

    /**
     * Get all users (admin only)
     */
    async getAllUsers() {
        return await this.makeRequest('/users');
    }

    /**
     * Get user by ID
     */
    async getUserById(userId) {
        return await this.makeRequest(`/users/${userId}`);
    }

    /**
     * Update user profile
     */
    async updateUserProfile(userId, profileData) {
        return await this.makeRequest(`/users/${userId}/profile`, {
            method: 'PUT',
            body: JSON.stringify(profileData)
        });
    }

    /**
     * Change password
     */
    async changePassword(userId, oldPassword, newPassword) {
        return await this.makeRequest(`/users/${userId}/password`, {
            method: 'PUT',
            body: JSON.stringify({ oldPassword, newPassword })
        });
    }

    // ==================== AUTHENTICATION OPERATIONS ====================

    /**
     * User login
     */
    async login(username, password) {
        const result = await this.makeRequest('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });

        if (result.success && result.data.token) {
            this.setAuthToken(result.data.token, result.data.rememberMe);
        }

        return result;
    }

    /**
     * User logout
     */
    async logout() {
        try {
            await this.makeRequest('/auth/logout', { method: 'POST' });
        } catch (error) {
            console.warn('Logout error:', error);
        } finally {
            this.clearAuthToken();
        }
    }

    /**
     * User registration
     */
    async register(userData) {
        return await this.makeRequest('/auth/register', {
            method: 'POST',
            body: JSON.stringify(userData)
        });
    }

    /**
     * Check authentication status
     */
    async checkAuth() {
        return await this.makeRequest('/auth/check');
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Check if user is authenticated
     */
    isAuthenticated() {
        return !!this.authToken;
    }

    /**
     * Get user role from token
     */
    getUserRole() {
        try {
            if (this.authToken) {
                const payload = JSON.parse(atob(this.authToken.split('.')[1]));
                return payload.role || 'user';
            }
            return null;
        } catch (error) {
            return null;
        }
    }

    /**
     * Check if user has permission
     */
    hasPermission(permission) {
        const role = this.getUserRole();
        const permissions = {
            admin: ['read', 'write', 'delete', 'manage_users', 'view_reports'],
            manager: ['read', 'write', 'view_reports'],
            user: ['read', 'write'],
            guest: ['read']
        };
        
        return permissions[role]?.includes(permission) || false;
    }

    /**
     * Handle API errors
     */
    handleError(error, context = '') {
        console.error(`Error in ${context}:`, error);
        
        let userMessage = 'An unexpected error occurred. Please try again.';
        
        if (error.message) {
            if (error.message.includes('Authentication required')) {
                userMessage = 'Please log in to continue.';
            } else if (error.message.includes('Network')) {
                userMessage = 'Network error. Please check your connection.';
            } else if (error.message.includes('HTTP 404')) {
                userMessage = 'The requested resource was not found.';
            } else if (error.message.includes('HTTP 500')) {
                userMessage = 'Server error. Please try again later.';
            } else {
                userMessage = error.message;
            }
        }
        
        return {
            error: true,
            message: userMessage,
            originalError: error
        };
    }

    /**
     * Test API connection
     */
    async testConnection() {
        try {
            const response = await this.makeRequest('/books');
            return { success: true, message: 'API connection successful', data: response };
        } catch (error) {
            return { success: false, message: 'API connection failed', error: error.message };
        }
    }
}

// Create global instance
const apiClient = new APIClient();

// Export for use in other modules
if (typeof module !== 'undefined' && module.exports) {
    module.exports = APIClient;
} else {
    // Browser environment
    window.APIClient = APIClient;
    window.apiClient = apiClient;
}
