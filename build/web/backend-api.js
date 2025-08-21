/**
 * Backend API Connection Handler
 * Simplified version for current frontend needs
 */

class BackendAPI {
    
    /**
     * Login user
     * @param {FormData} formData - Form data with username, password, userType
     * @returns {Promise} - JSON response from server
     */
    static async login(formData) {
        try {
            const response = await fetch('/login', {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            return await response.json();
        } catch (error) {
            console.error('Login error:', error);
            throw error;
        }
    }
    
    /**
     * Register user
     * @param {FormData} formData - Form data with username, email, password, userType
     * @returns {Promise} - JSON response from server
     */
    static async register(formData) {
        try {
            const response = await fetch('/register', {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            return await response.json();
        } catch (error) {
            console.error('Registration error:', error);
            throw error;
        }
    }
    
    /**
     * Logout user
     * @returns {Promise} - JSON response from server
     */
    static async logout() {
        try {
            const response = await fetch('/login?action=logout', {
                method: 'GET'
            });
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            return await response.json();
        } catch (error) {
            console.error('Logout error:', error);
            throw error;
        }
    }
    
    /**
     * Check if user is logged in
     * @returns {boolean} - True if user is logged in
     */
    static isLoggedIn() {
        return sessionStorage.getItem('username') !== null;
    }
    
    /**
     * Get current user type
     * @returns {string} - User role (admin, user, etc.)
     */
    static getUserType() {
        return sessionStorage.getItem('userType') || 'user';
    }
    
    /**
     * Get current username
     * @returns {string} - Current username
     */
    static getUsername() {
        return sessionStorage.getItem('username') || '';
    }
    
    /**
     * Show error message
     * @param {string} message - Error message
     * @param {string} elementId - Element ID to show error in
     */
    static showError(message, elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.textContent = message;
            element.style.display = 'block';
            element.className = 'error-message';
        }
    }
    
    /**
     * Hide error message
     * @param {string} elementId - Element ID to hide error in
     */
    static hideError(elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.style.display = 'none';
        }
    }
    
    /**
     * Show success message
     * @param {string} message - Success message
     * @param {string} elementId - Element ID to show success in
     */
    static showSuccess(message, elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.textContent = message;
            element.style.display = 'block';
            element.className = 'success-message';
        }
    }
    
    /**
     * Hide success message
     * @param {string} elementId - Element ID to hide success in
     */
    static hideSuccess(elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.style.display = 'none';
        }
    }
    
    /**
     * Handle API response
     * @param {Object} response - API response object
     * @param {string} successMessage - Success message to show
     * @param {string} errorElementId - Element ID for error messages
     * @param {string} successElementId - Element ID for success messages
     * @returns {boolean} - True if successful
     */
    static handleResponse(response, successMessage, errorElementId, successElementId) {
        if (response.success) {
            if (successMessage) {
                this.showSuccess(successMessage, successElementId);
            }
            if (errorElementId) {
                this.hideError(errorElementId);
            }
            return true;
        } else {
            if (errorElementId) {
                this.showError(response.message, errorElementId);
            }
            if (successElementId) {
                this.hideSuccess(successElementId);
            }
            return false;
        }
    }
}

// Export for use in other modules
if (typeof module !== 'undefined' && module.exports) {
    module.exports = BackendAPI;
} 