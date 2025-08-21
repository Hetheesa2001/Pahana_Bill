/**
 * Enhanced Backend API for Pahana Bookshop Billing System
 * Handles all backend operations with proper error handling and data management
 */

class EnhancedBackendAPI {
    constructor() {
        this.baseURL = '/api';
        this.endpoints = {
            books: '/books',
            customers: '/customers',
            bills: '/bills',
            users: '/users'
        };
        this.authToken = this.getAuthToken();
    }

    /**
     * Get authentication token from localStorage
     */
    getAuthToken() {
        return localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
    }

    /**
     * Set authentication token
     */
    setAuthToken(token, rememberMe = false) {
        if (rememberMe) {
            localStorage.setItem('authToken', token);
        } else {
            sessionStorage.setItem('authToken', token);
        }
        this.authToken = token;
    }

    /**
     * Clear authentication token
     */
    clearAuthToken() {
        localStorage.removeItem('authToken');
        sessionStorage.removeItem('authToken');
        this.authToken = null;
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

    /**
     * Authentication Methods
     */
    async login(username, password) {
        try {
            const response = await this.makeRequest('/auth/login', {
                method: 'POST',
                body: JSON.stringify({ username, password })
            });

            if (response.success && response.data.token) {
                this.setAuthToken(response.data.token, response.data.rememberMe);
                return response;
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            throw error;
        }
    }

    async logout() {
        try {
            await this.makeRequest('/auth/logout', { method: 'POST' });
        } catch (error) {
            console.warn('Logout error:', error);
        } finally {
            this.clearAuthToken();
        }
    }

    async register(userData) {
        return await this.makeRequest('/auth/register', {
            method: 'POST',
            body: JSON.stringify(userData)
        });
    }

    /**
     * Book Management Methods
     */
    async getAllBooks() {
        return await this.makeRequest(this.endpoints.books);
    }

    async getBookById(bookId) {
        return await this.makeRequest(`${this.endpoints.books}/${bookId}`);
    }

    async searchBooks(query) {
        return await this.makeRequest(`${this.endpoints.books}/search?q=${encodeURIComponent(query)}`);
    }

    async getBooksByCategory(categoryId) {
        return await this.makeRequest(`${this.endpoints.books}/category/${categoryId}`);
    }

    async getLowStockBooks() {
        return await this.makeRequest(`${this.endpoints.books}/low-stock`);
    }

    async createBook(bookData) {
        return await this.makeRequest(this.endpoints.books, {
            method: 'POST',
            body: JSON.stringify(bookData)
        });
    }

    async updateBook(bookId, bookData) {
        return await this.makeRequest(`${this.endpoints.books}/${bookId}`, {
            method: 'PUT',
            body: JSON.stringify(bookData)
        });
    }

    async deleteBook(bookId) {
        return await this.makeRequest(`${this.endpoints.books}/${bookId}`, {
            method: 'DELETE'
        });
    }

    async updateBookStock(bookId, newStock) {
        return await this.makeRequest(`${this.endpoints.books}/${bookId}/stock`, {
            method: 'PATCH',
            body: JSON.stringify({ stockQuantity: newStock })
        });
    }

    /**
     * Customer Management Methods
     */
    async getAllCustomers() {
        return await this.makeRequest(this.endpoints.customers);
    }

    async getCustomerById(customerId) {
        return await this.makeRequest(`${this.endpoints.customers}/${customerId}`);
    }

    async searchCustomers(query) {
        return await this.makeRequest(`${this.endpoints.customers}/search?q=${encodeURIComponent(query)}`);
    }

    async createCustomer(customerData) {
        return await this.makeRequest(this.endpoints.customers, {
            method: 'POST',
            body: JSON.stringify(customerData)
        });
    }

    async updateCustomer(customerId, customerData) {
        return await this.makeRequest(`${this.endpoints.customers}/${customerId}`, {
            method: 'PUT',
            body: JSON.stringify(customerData)
        });
    }

    async deleteCustomer(customerId) {
        return await this.makeRequest(`${this.endpoints.customers}/${customerId}`, {
            method: 'DELETE'
        });
    }

    async customerExists(customerId) {
        try {
            const response = await this.getCustomerById(customerId);
            return response.success && response.data !== null;
        } catch (error) {
            return false;
        }
    }

    /**
     * Billing Methods
     */
    async createBill(billData) {
        return await this.makeRequest(this.endpoints.bills, {
            method: 'POST',
            body: JSON.stringify(billData)
        });
    }

    async getBillById(billId) {
        return await this.makeRequest(`${this.endpoints.bills}/${billId}`);
    }

    async getBillsByCustomer(customerId) {
        return await this.makeRequest(`${this.endpoints.bills}/customer?id=${customerId}`);
    }

    async getAllBills(filters = {}) {
        const queryParams = new URLSearchParams();
        Object.entries(filters).forEach(([key, value]) => {
            if (value !== undefined && value !== null) {
                queryParams.append(key, value);
            }
        });
        
        const queryString = queryParams.toString();
        const endpoint = queryString ? `${this.endpoints.bills}?${queryString}` : this.endpoints.bills;
        
        return await this.makeRequest(endpoint);
    }

    async updateBillStatus(billId, newStatus) {
        return await this.makeRequest(`${this.endpoints.bills}/${billId}`, {
            method: 'PUT',
            body: JSON.stringify({ status: newStatus })
        });
    }

    async deleteBill(billId) {
        return await this.makeRequest(`${this.endpoints.bills}/${billId}`, {
            method: 'DELETE'
        });
    }

    /**
     * User Management Methods
     */
    async getAllUsers() {
        return await this.makeRequest(this.endpoints.users);
    }

    async getUserById(userId) {
        return await this.makeRequest(`${this.endpoints.users}/${userId}`);
    }

    async updateUserProfile(userId, profileData) {
        return await this.makeRequest(`${this.endpoints.users}/${userId}/profile`, {
            method: 'PUT',
            body: JSON.stringify(profileData)
        });
    }

    async changePassword(userId, oldPassword, newPassword) {
        return await this.makeRequest(`${this.endpoints.users}/${userId}/password`, {
            method: 'PUT',
            body: JSON.stringify({ oldPassword, newPassword })
        });
    }

    /**
     * Reporting Methods
     */
    async getSalesReport(startDate, endDate, groupBy = 'day') {
        return await this.makeRequest('/reports/sales', {
            method: 'POST',
            body: JSON.stringify({ startDate, endDate, groupBy })
        });
    }

    async getInventoryReport() {
        return await this.makeRequest('/reports/inventory');
    }

    async getCustomerReport(customerId, startDate, endDate) {
        return await this.makeRequest('/reports/customer', {
            method: 'POST',
            body: JSON.stringify({ customerId, startDate, endDate })
        });
    }

    async getDailyStats() {
        return await this.makeRequest('/reports/daily-stats');
    }

    /**
     * Utility Methods
     */
    async validateBookAvailability(bookId, quantity) {
        try {
            const book = await this.getBookById(bookId);
            if (book.success && book.data) {
                return book.data.stockQuantity >= quantity;
            }
            return false;
        } catch (error) {
            return false;
        }
    }

    async calculateBillTotals(items, discountPercentage = 0, taxRate = 15) {
        try {
            const subtotal = items.reduce((sum, item) => sum + (item.unitPrice * item.quantity), 0);
            const discountAmount = (subtotal * discountPercentage) / 100;
            const taxableAmount = subtotal - discountAmount;
            const taxAmount = (taxableAmount * taxRate) / 100;
            const total = taxableAmount + taxAmount;

            return {
                subtotal: parseFloat(subtotal.toFixed(2)),
                discountAmount: parseFloat(discountAmount.toFixed(2)),
                taxAmount: parseFloat(taxAmount.toFixed(2)),
                total: parseFloat(total.toFixed(2))
            };
        } catch (error) {
            console.error('Error calculating bill totals:', error);
            throw new Error('Failed to calculate bill totals');
        }
    }

    /**
     * Error Handling and Validation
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
     * Data Validation Methods
     */
    validateBookData(bookData) {
        const errors = [];
        
        if (!bookData.title || bookData.title.trim().length < 2) {
            errors.push('Book title must be at least 2 characters long');
        }
        
        if (!bookData.author || bookData.author.trim().length < 2) {
            errors.push('Author name must be at least 2 characters long');
        }
        
        if (!bookData.isbn || bookData.isbn.trim().length < 10) {
            errors.push('ISBN must be at least 10 characters long');
        }
        
        if (!bookData.price || bookData.price <= 0) {
            errors.push('Price must be greater than 0');
        }
        
        if (bookData.stockQuantity < 0) {
            errors.push('Stock quantity cannot be negative');
        }
        
        return {
            isValid: errors.length === 0,
            errors
        };
    }

    validateCustomerData(customerData) {
        const errors = [];
        
        if (!customerData.firstName || customerData.firstName.trim().length < 2) {
            errors.push('First name must be at least 2 characters long');
        }
        
        if (!customerData.lastName || customerData.lastName.trim().length < 2) {
            errors.push('Last name must be at least 2 characters long');
        }
        
        if (!customerData.email || !this.isValidEmail(customerData.email)) {
            errors.push('Please enter a valid email address');
        }
        
        if (customerData.phone && !this.isValidPhone(customerData.phone)) {
            errors.push('Please enter a valid phone number');
        }
        
        return {
            isValid: errors.length === 0,
            errors
        };
    }

    validateBillData(billData) {
        const errors = [];
        
        if (!billData.customerId) {
            errors.push('Customer must be selected');
        }
        
        if (!billData.items || billData.items.length === 0) {
            errors.push('Bill must contain at least one item');
        }
        
        if (!billData.paymentMethod) {
            errors.push('Payment method must be selected');
        }
        
        if (billData.discountPercentage < 0 || billData.discountPercentage > 25) {
            errors.push('Discount must be between 0% and 25%');
        }
        
        return {
            isValid: errors.length === 0,
            errors
        };
    }

    /**
     * Helper Methods
     */
    isValidEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    isValidPhone(phone) {
        const phoneRegex = /^[\+]?[1-9][\d]{0,15}$/;
        return phoneRegex.test(phone.replace(/[\s\-\(\)]/g, ''));
    }

    formatCurrency(amount, currency = 'Rs.') {
        return `${currency} ${parseFloat(amount).toFixed(2)}`;
    }

    formatDate(date) {
        return new Date(date).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    }

    formatDateTime(dateTime) {
        return new Date(dateTime).toLocaleString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    /**
     * Local Storage Management
     */
    saveToLocalStorage(key, data) {
        try {
            localStorage.setItem(key, JSON.stringify(data));
        } catch (error) {
            console.warn('Failed to save to localStorage:', error);
        }
    }

    getFromLocalStorage(key) {
        try {
            const data = localStorage.getItem(key);
            return data ? JSON.parse(data) : null;
        } catch (error) {
            console.warn('Failed to read from localStorage:', error);
            return null;
        }
    }

    removeFromLocalStorage(key) {
        try {
            localStorage.removeItem(key);
        } catch (error) {
            console.warn('Failed to remove from localStorage:', error);
        }
    }

    /**
     * Session Management
     */
    isAuthenticated() {
        return !!this.authToken;
    }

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
}

// Export for use in other modules
if (typeof module !== 'undefined' && module.exports) {
    module.exports = EnhancedBackendAPI;
} else {
    // Browser environment
    window.EnhancedBackendAPI = EnhancedBackendAPI;
}
