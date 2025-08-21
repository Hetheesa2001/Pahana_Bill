/**
 * Navigation System for Pahana Bill System
 * Handles page navigation and user session management
 */

// Navigation configuration
const NAV_CONFIG = {
    pages: {
        login: 'Login.html',
        register: 'Register.html',
        dashboard: 'dashboard.html',
        adminDashboard: 'AdminDashboard.html',
        userDashboard: 'UserDashboard.html',
        bookManagement: 'BookManagement.html',
        customerManagement: 'CustomerManagement.html',
        billingSystem: 'BillingSystem.html',
        refundManagement: 'RefundManagement.html',
        report: 'Report.html',
        help: 'Help.html',
        user: 'User.html',
        useBookShopData: 'UseBookShopData.html'
    },
    
    // Page access permissions
    permissions: {
        login: ['public'],
        register: ['public'],
        dashboard: ['admin', 'user'],
        adminDashboard: ['admin'],
        userDashboard: ['user'],
        bookManagement: ['admin'],
        customerManagement: ['admin'],
        billingSystem: ['admin'],
        refundManagement: ['admin'],
        report: ['admin'],
        help: ['admin', 'user'],
        user: ['user'],
        useBookShopData: ['admin', 'user']
    }
};

// Navigation functions
function navigateTo(pageName) {
    if (NAV_CONFIG.pages[pageName]) {
        window.location.href = NAV_CONFIG.pages[pageName];
    } else {
        console.error('Page not found:', pageName);
    }
}

function navigateToWithParams(pageName, params = {}) {
    if (NAV_CONFIG.pages[pageName]) {
        const url = new URL(NAV_CONFIG.pages[pageName], window.location.origin);
        Object.keys(params).forEach(key => {
            url.searchParams.append(key, params[key]);
        });
        window.location.href = url.toString();
    } else {
        console.error('Page not found:', pageName);
    }
}

function goToLogin() {
    navigateTo('login');
}

function goToRegister() {
    navigateTo('register');
}

function goToDashboard() {
    navigateTo('dashboard');
}

function goToAdminDashboard() {
    navigateTo('adminDashboard');
}

function goToUserDashboard() {
    navigateTo('userDashboard');
}

function goToBookManagement() {
    navigateTo('bookManagement');
}

function goToCustomerManagement() {
    navigateTo('customerManagement');
}

function goToBillingSystem() {
    navigateTo('billingSystem');
}

function goToRefundManagement() {
    navigateTo('refundManagement');
}

function goToReport() {
    navigateTo('report');
}

function goToHelp() {
    navigateTo('help');
}

function goToUser() {
    navigateTo('user');
}

function goToUseBookShopData() {
    navigateTo('useBookShopData');
}

// Session management
function checkUserSession() {
    // Check if user is logged in
    const userType = sessionStorage.getItem('userType');
    const username = sessionStorage.getItem('username');
    
    if (!userType || !username) {
        // Not logged in, redirect to login
        if (!window.location.href.includes('Login.html') && !window.location.href.includes('Register.html')) {
            goToLogin();
        }
        return false;
    }
    
    return true;
}

function getUserType() {
    return sessionStorage.getItem('userType') || 'public';
}

function getUsername() {
    return sessionStorage.getItem('username') || '';
}

function isAdmin() {
    return getUserType() === 'admin';
}

function isUser() {
    return getUserType() === 'user';
}

function logout() {
    // Clear session
    sessionStorage.removeItem('userType');
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('email');
    
    // Call logout endpoint
    fetch('login?action=logout')
        .then(() => {
            goToLogin();
        })
        .catch(() => {
            goToLogin();
        });
}

// Page access control
function checkPageAccess() {
    const currentPage = getCurrentPageName();
    const userType = getUserType();
    
    if (currentPage && NAV_CONFIG.permissions[currentPage]) {
        const allowedRoles = NAV_CONFIG.permissions[currentPage];
        if (!allowedRoles.includes('public') && !allowedRoles.includes(userType)) {
            // Unauthorized access
            if (userType === 'admin') {
                goToAdminDashboard();
            } else if (userType === 'user') {
                goToUserDashboard();
            } else {
                goToLogin();
            }
            return false;
        }
    }
    
    return true;
}

function getCurrentPageName() {
    const path = window.location.pathname;
    const page = Object.keys(NAV_CONFIG.pages).find(key => 
        path.includes(NAV_CONFIG.pages[key])
    );
    return page || null;
}

// Navigation menu builder
function buildNavigationMenu() {
    const userType = getUserType();
    const username = getUsername();
    
    if (!userType || userType === 'public') {
        return buildPublicMenu();
    }
    
    return userType === 'admin' ? buildAdminMenu(username) : buildUserMenu(username);
}

function buildPublicMenu() {
    return `
        <div class="nav-container">
            <div class="nav-brand">
                <i class="lucide lucide-book-open"></i>
                <span>Pahana Edu</span>
            </div>
            <div class="nav-links">
                <a href="Login.html" class="nav-link">Login</a>
                <a href="Register.html" class="nav-link">Register</a>
            </div>
        </div>
    `;
}

function buildAdminMenu(username) {
    return `
        <div class="nav-container">
            <div class="nav-brand">
                <i class="lucide lucide-book-open"></i>
                <span>Pahana Edu - Admin</span>
            </div>
            <div class="nav-links">
                <a href="dashboard.html" class="nav-link">Dashboard</a>
                <a href="BookManagement.html" class="nav-link">Books</a>
                <a href="CustomerManagement.html" class="nav-link">Customers</a>
                <a href="BillingSystem.html" class="nav-link">Billing</a>
                <a href="RefundManagement.html" class="nav-link">Refunds</a>
                <a href="Report.html" class="nav-link">Reports</a>
                <a href="Help.html" class="nav-link">Help</a>
                <div class="nav-user">
                    <span>Welcome, ${username}</span>
                    <button onclick="logout()" class="nav-logout">Logout</button>
                </div>
            </div>
        </div>
    `;
}

function buildUserMenu(username) {
    return `
        <div class="nav-container">
            <div class="nav-brand">
                <i class="lucide lucide-book-open"></i>
                <span>Pahana Edu - User</span>
            </div>
            <div class="nav-links">
                <a href="UserDashboard.html" class="nav-link">Dashboard</a>
                <a href="User.html" class="nav-link">Profile</a>
                <a href="UseBookShopData.html" class="nav-link">Browse Books</a>
                <a href="Help.html" class="nav-link">Help</a>
                <div class="nav-user">
                    <span>Welcome, ${username}</span>
                    <button onclick="logout()" class="nav-logout">Logout</button>
                </div>
            </div>
        </div>
    `;
}

// Initialize navigation
function initializeNavigation() {
    // Check session on page load
    checkUserSession();
    
    // Check page access
    checkPageAccess();
    
    // Build and insert navigation
    const navElement = document.getElementById('navigation');
    if (navElement) {
        navElement.innerHTML = buildNavigationMenu();
    }
    
    // Add navigation styles if not already present
    if (!document.getElementById('nav-styles')) {
        addNavigationStyles();
    }
}

function addNavigationStyles() {
    const style = document.createElement('style');
    style.id = 'nav-styles';
    style.textContent = `
        .nav-container {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 1rem 2rem;
            background: white;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 2rem;
        }
        
        .nav-brand {
            display: flex;
            align-items: center;
            gap: 0.5rem;
            font-weight: 700;
            font-size: 1.2rem;
            color: #4f46e5;
        }
        
        .nav-brand i {
            font-size: 1.5rem;
        }
        
        .nav-links {
            display: flex;
            align-items: center;
            gap: 1.5rem;
        }
        
        .nav-link {
            text-decoration: none;
            color: #6b7280;
            font-weight: 500;
            padding: 0.5rem 1rem;
            border-radius: 5px;
            transition: all 0.3s;
        }
        
        .nav-link:hover {
            color: #4f46e5;
            background: #f3f4f6;
        }
        
        .nav-user {
            display: flex;
            align-items: center;
            gap: 1rem;
            margin-left: 1rem;
            padding-left: 1rem;
            border-left: 1px solid #e5e7eb;
        }
        
        .nav-logout {
            background: #dc2626;
            color: white;
            border: none;
            padding: 0.5rem 1rem;
            border-radius: 5px;
            cursor: pointer;
            font-size: 0.9rem;
        }
        
        .nav-logout:hover {
            background: #b91c1c;
        }
        
        @media (max-width: 768px) {
            .nav-container {
                flex-direction: column;
                gap: 1rem;
                padding: 1rem;
            }
            
            .nav-links {
                flex-wrap: wrap;
                justify-content: center;
                gap: 0.5rem;
            }
            
            .nav-user {
                border-left: none;
                border-top: 1px solid #e5e7eb;
                padding-left: 0;
                padding-top: 1rem;
                margin-left: 0;
            }
        }
    `;
    document.head.appendChild(style);
}

// Auto-initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeNavigation();
});

// Export functions for use in other scripts
window.Navigation = {
    navigateTo,
    navigateToWithParams,
    goToLogin,
    goToRegister,
    goToDashboard,
    goToAdminDashboard,
    goToUserDashboard,
    goToBookManagement,
    goToCustomerManagement,
    goToBillingSystem,
    goToRefundManagement,
    goToReport,
    goToHelp,
    goToUser,
    goToUseBookShopData,
    logout,
    checkUserSession,
    getUserType,
    getUsername,
    isAdmin,
    isUser,
    buildNavigationMenu,
    initializeNavigation
}; 