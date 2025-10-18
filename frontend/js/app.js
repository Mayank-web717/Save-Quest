// Main Application Controller
class App {
    constructor() {
        this.currentSection = 'dashboard';
        this.init();
    }

    init() {
        this.setupNavigation();
        this.setupModalCloseHandlers();
        
        // Wait for auth to initialize
        setTimeout(() => {
            if (auth.getCurrentUser()) {
                this.showSection('dashboard');
            }
        }, 100);
    }

    setupNavigation() {
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                const section = link.dataset.section;
                this.showSection(section);
            });
        });
    }

    setupModalCloseHandlers() {
        // Close modals when clicking outside
        document.querySelectorAll('.modal').forEach(modal => {
            modal.addEventListener('click', (e) => {
                if (e.target === modal) {
                    modal.classList.remove('active');
                }
            });
        });

        // Close modals with Escape key
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                document.querySelectorAll('.modal.active').forEach(modal => {
                    modal.classList.remove('active');
                });
            }
        });
    }

    showSection(sectionName) {
        // Update navigation
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.toggle('active', link.dataset.section === sectionName);
        });

        // Update sections
        document.querySelectorAll('.content-section').forEach(section => {
            section.classList.remove('active');
        });
        
        document.getElementById(`${sectionName}-section`).classList.add('active');
        this.currentSection = sectionName;

        // Load section data
        this.loadSectionData(sectionName);
    }

    async loadSectionData(sectionName) {
        try {
            switch (sectionName) {
                case 'dashboard':
                    await dashboard.load();
                    break;
                case 'goals':
                    await goals.load();
                    break;
                case 'achievements':
                    await achievements.load();
                    break;
                case 'leaderboard':
                    await leaderboard.load();
                    break;
                case 'profile':
                    await profile.load();
                    break;
            }
        } catch (error) {
            console.error(`Failed to load ${sectionName} data:`, error);
            notifications.error(`Failed to load ${sectionName} data`);
        }
    }

    // Utility methods
    formatCurrency(amount) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    }

    formatDate(dateString) {
        return new Date(dateString).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    }

    formatDateTime(dateString) {
        return new Date(dateString).toLocaleString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    // Show loading state
    showLoading(element, loading = true) {
        if (loading) {
            element.style.opacity = '0.6';
            element.style.pointerEvents = 'none';
        } else {
            element.style.opacity = '1';
            element.style.pointerEvents = 'auto';
        }
    }

    // Animate number changes
    animateNumber(element, from, to, duration = 1000) {
        const start = Date.now();
        const range = to - from;
        
        const timer = setInterval(() => {
            const now = Date.now();
            const elapsed = now - start;
            const progress = Math.min(elapsed / duration, 1);
            
            const current = from + (range * this.easeOutCubic(progress));
            element.textContent = Math.round(current);
            
            if (progress === 1) {
                clearInterval(timer);
            }
        }, 16);
    }

    // Easing function for animations
    easeOutCubic(t) {
        return 1 - Math.pow(1 - t, 3);
    }

    // Debounce function for search/filter inputs
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }

    // Check if user is online
    isOnline() {
        return navigator.onLine;
    }

    // Handle offline/online events
    setupOfflineHandling() {
        window.addEventListener('online', () => {
            notifications.success('Connection restored!');
            this.loadSectionData(this.currentSection);
        });

        window.addEventListener('offline', () => {
            notifications.warning('You are offline. Some features may not work.');
        });
    }
}

// Initialize app when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.app = new App();
    
    // Setup offline handling
    app.setupOfflineHandling();
    
    // Hide loading screen after initialization
    setTimeout(() => {
        document.getElementById('loading-screen').style.display = 'none';
    }, 1000);
});

// Global error handler
window.addEventListener('error', (e) => {
    console.error('Global error:', e.error);
    notifications.error('An unexpected error occurred. Please try again.');
});

// Handle unhandled promise rejections
window.addEventListener('unhandledrejection', (e) => {
    console.error('Unhandled promise rejection:', e.reason);
    notifications.error('An error occurred while processing your request.');
});
