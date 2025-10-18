// API Configuration and Helper Functions
class API {
    constructor() {
        this.baseURL = 'http://localhost:8080/api';
        this.token = localStorage.getItem('authToken');
        this.dbConnected = false;
        this.retryCount = 0;
        this.maxRetries = 3;
        this.init();
    }
    
    async init() {
        await this.checkDatabaseConnection();
    }
    
    // Check if the database is connected with retry logic
    async checkDatabaseConnection() {
        while (this.retryCount < this.maxRetries) {
            try {
                const response = await fetch(`${this.baseURL}/test/health`, {
                    method: 'GET',
                    headers: {
                        'Accept': 'application/json'
                    }
                });
                
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                
                const data = await response.json();
                this.dbConnected = data.status === 'OK';
                console.log(`Backend server status: ${this.dbConnected ? 'Connected' : 'Disconnected'}`);
                return this.dbConnected;
            } catch (error) {
                this.retryCount++;
                console.warn(`Connection attempt ${this.retryCount} failed. ${this.maxRetries - this.retryCount} attempts remaining.`);
                if (this.retryCount < this.maxRetries) {
                    await new Promise(resolve => setTimeout(resolve, 2000)); // Wait 2 seconds before retry
                } else {
                    console.error('All connection attempts failed:', error);
                    this.dbConnected = false;
                    return false;
                }
            }
        }
    }

    // Set authentication token
    setToken(token) {
        this.token = token;
        localStorage.setItem('authToken', token);
    }

    // Clear authentication token
    clearToken() {
        this.token = null;
        localStorage.removeItem('authToken');
    }

    // Get headers with authentication
    getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };
        
        if (this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }
        
        return headers;
    }
    
    async ensureConnection() {
        if (!this.dbConnected) {
            notifications.warning('Database connection not established yet. Please start the backend server.');
            await this.checkDatabaseConnection();
        }
        
        if (!this.dbConnected) {
            throw new Error('Database connection not available. Please start the backend server.');
        }
    }

    // Generic request method
    async request(endpoint, options = {}) {
        await this.ensureConnection();
        
        const url = `${this.baseURL}${endpoint}`;
        const config = {
            headers: this.getHeaders(),
            ...options
        };

        try {
            const response = await fetch(url, config);
            
            if (response.status === 401) {
                this.clearToken();
                window.location.reload();
                return;
            }

            const data = await response.json();
            
            if (!response.ok) {
                throw new Error(data.error || `HTTP error! status: ${response.status}`);
            }
            
            return data;
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    }

    // Authentication methods
    async login(username, password) {
        return this.request('/auth/signin', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
    }

    async signup(userData) {
        return this.request('/auth/signup', {
            method: 'POST',
            body: JSON.stringify(userData)
        });
    }

    // User methods
    async getUserProfile() {
        return this.request('/user/profile');
    }

    async getDashboard() {
        return this.request('/user/dashboard');
    }

    async getUserAchievements() {
        return this.request('/user/achievements');
    }

    async getLeaderboard(type = 'points') {
        return this.request(`/user/leaderboard/${type}`);
    }

    async updateProfile(updates) {
        return this.request('/user/profile', {
            method: 'PUT',
            body: JSON.stringify(updates)
        });
    }

    // Goals methods
    async getGoals() {
        return this.request('/goals');
    }

    async getActiveGoals() {
        return this.request('/goals/active');
    }

    async getGoal(id) {
        return this.request(`/goals/${id}`);
    }

    async createGoal(goalData) {
        return this.request('/goals', {
            method: 'POST',
            body: JSON.stringify(goalData)
        });
    }

    async updateGoal(id, goalData) {
        return this.request(`/goals/${id}`, {
            method: 'PUT',
            body: JSON.stringify(goalData)
        });
    }

    async deleteGoal(id) {
        return this.request(`/goals/${id}`, {
            method: 'DELETE'
        });
    }

    async addSavings(goalId, amount, description = '') {
        return this.request(`/goals/${goalId}/deposit`, {
            method: 'POST',
            body: JSON.stringify({ amount, description })
        });
    }

    async withdrawSavings(goalId, amount, description = '') {
        return this.request(`/goals/${goalId}/withdraw`, {
            method: 'POST',
            body: JSON.stringify({ amount, description })
        });
    }

    async getGoalTransactions(goalId) {
        return this.request(`/goals/${goalId}/transactions`);
    }
}

// Create global API instance
window.api = new API();
