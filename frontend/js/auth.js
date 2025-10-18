// Authentication Management
class AuthManager {
    constructor() {
        this.currentUser = null;
        this.init();
    }

    async init() {
        // Check if user is already logged in
        const token = localStorage.getItem('authToken');
        const userData = localStorage.getItem('userData');
        
        if (token && userData) {
            api.setToken(token);
            try {
                // Validate token and refresh user data from server
                const freshUser = await api.getUserProfile();
                this.currentUser = {
                    id: freshUser.id,
                    username: freshUser.username,
                    email: freshUser.email,
                    firstName: freshUser.firstName,
                    lastName: freshUser.lastName,
                    totalPoints: freshUser.totalPoints,
                    currentStreak: freshUser.currentStreak
                };
                localStorage.setItem('userData', JSON.stringify(this.currentUser));
                this.showMainApp();
            } catch (e) {
                // Invalid/expired token; clear and show login
                api.clearToken();
                localStorage.removeItem('userData');
                this.currentUser = null;
                this.showAuthModal();
            }
        } else {
            this.showAuthModal();
        }

        this.setupEventListeners();
    }

    setupEventListeners() {
        // Auth tab switching
        document.querySelectorAll('.auth-tab').forEach(tab => {
            tab.addEventListener('click', () => this.switchAuthTab(tab.dataset.tab));
        });

        // Form submissions
        document.getElementById('login-form').addEventListener('submit', (e) => this.handleLogin(e));
        document.getElementById('signup-form').addEventListener('submit', (e) => this.handleSignup(e));

        // Logout
        document.getElementById('logout-btn').addEventListener('click', () => this.logout());
    }

    switchAuthTab(tab) {
        // Update tab buttons
        document.querySelectorAll('.auth-tab').forEach(t => t.classList.remove('active'));
        document.querySelector(`[data-tab="${tab}"]`).classList.add('active');

        // Update forms
        document.querySelectorAll('.auth-form').forEach(f => f.classList.remove('active'));
        document.getElementById(`${tab}-form`).classList.add('active');

        // Clear errors
        this.clearAuthErrors();
    }

    async handleLogin(e) {
        e.preventDefault();
        
        const username = document.getElementById('login-username').value;
        const password = document.getElementById('login-password').value;

        try {
            this.showAuthLoading(true);
            const response = await api.login(username, password);
            
            // Store user data and token
            this.currentUser = {
                id: response.id,
                username: response.username,
                email: response.email,
                firstName: response.firstName,
                lastName: response.lastName,
                totalPoints: response.totalPoints,
                currentStreak: response.currentStreak
            };
            
            localStorage.setItem('userData', JSON.stringify(this.currentUser));
            api.setToken(response.token);
            
            this.showMainApp();
            notifications.show('Welcome back!', 'success');
            
        } catch (error) {
            this.showAuthError('login', error.message);
        } finally {
            this.showAuthLoading(false);
        }
    }

    async handleSignup(e) {
        e.preventDefault();
        
        const userData = {
            username: document.getElementById('signup-username').value,
            email: document.getElementById('signup-email').value,
            password: document.getElementById('signup-password').value,
            firstName: document.getElementById('signup-firstname').value,
            lastName: document.getElementById('signup-lastname').value
        };

        try {
            this.showAuthLoading(true);
            await api.signup(userData);
            
            notifications.show('Account created successfully! Please login.', 'success');
            this.switchAuthTab('login');
            
        } catch (error) {
            this.showAuthError('signup', error.message);
        } finally {
            this.showAuthLoading(false);
        }
    }

    logout() {
        // Clear stored data
        localStorage.removeItem('authToken');
        localStorage.removeItem('userData');
        api.clearToken();
        this.currentUser = null;
        
        // Show auth modal
        this.showAuthModal();
        notifications.show('Logged out successfully', 'success');
    }

    showAuthModal() {
        document.getElementById('auth-modal').classList.add('active');
        document.getElementById('navbar').style.display = 'none';
        document.getElementById('main-content').style.display = 'none';
        document.getElementById('loading-screen').style.display = 'none';
    }

    showMainApp() {
        document.getElementById('auth-modal').classList.remove('active');
        document.getElementById('navbar').style.display = 'block';
        document.getElementById('main-content').style.display = 'block';
        document.getElementById('loading-screen').style.display = 'none';
        
        // Update user info in navbar
        this.updateNavbarUserInfo();
        
        // Load dashboard
        if (window.dashboard) {
            dashboard.load();
        }
    }

    updateNavbarUserInfo() {
        if (this.currentUser) {
            document.getElementById('user-points').textContent = this.currentUser.totalPoints || 0;
            document.getElementById('user-streak').textContent = this.currentUser.currentStreak || 0;
        }
    }

    showAuthError(form, message) {
        const errorElement = document.getElementById(`${form}-error`);
        errorElement.textContent = message;
        errorElement.style.display = 'block';
    }

    clearAuthErrors() {
        document.querySelectorAll('.auth-error').forEach(error => {
            error.textContent = '';
            error.style.display = 'none';
        });
    }

    showAuthLoading(loading) {
        const loginBtn = document.querySelector('#login-form button[type="submit"]');
        const signupBtn = document.querySelector('#signup-form button[type="submit"]');
        
        if (loading) {
            loginBtn.disabled = true;
            signupBtn.disabled = true;
            loginBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Logging in...';
            signupBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Creating Account...';
        } else {
            loginBtn.disabled = false;
            signupBtn.disabled = false;
            loginBtn.innerHTML = '<i class="fas fa-sign-in-alt"></i> Login';
            signupBtn.innerHTML = '<i class="fas fa-user-plus"></i> Create Account';
        }
    }

    getCurrentUser() {
        return this.currentUser;
    }

    updateCurrentUser(updates) {
        if (this.currentUser) {
            Object.assign(this.currentUser, updates);
            localStorage.setItem('userData', JSON.stringify(this.currentUser));
            this.updateNavbarUserInfo();
        }
    }
}

// Initialize auth manager
window.auth = new AuthManager();
