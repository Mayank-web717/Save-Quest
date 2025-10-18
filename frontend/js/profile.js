// Profile Management
class ProfileManager {
    constructor() {
        this.user = null;
    }

    async load() {
        try {
            this.user = await api.getUserProfile();
            this.render();
        } catch (error) {
            console.error('Failed to load profile:', error);
            notifications.error('Failed to load profile');
        }
    }

    render() {
        if (!this.user) return;

        // Update profile info
        document.getElementById('profile-name').textContent = this.getDisplayName();
        document.getElementById('profile-email').textContent = this.user.email;
        document.getElementById('profile-points').textContent = this.user.totalPoints || 0;
        document.getElementById('profile-longest-streak').textContent = this.user.longestStreak || 0;
        
        // Get completed goals count (this would ideally come from API)
        this.updateCompletedGoalsCount();
    }

    getDisplayName() {
        if (this.user.firstName && this.user.lastName) {
            return `${this.user.firstName} ${this.user.lastName}`;
        }
        return this.user.username;
    }

    async updateCompletedGoalsCount() {
        try {
            const goals = await api.getGoals();
            const completedGoals = goals.filter(goal => goal.status === 'COMPLETED').length;
            document.getElementById('profile-completed-goals').textContent = completedGoals;
        } catch (error) {
            console.error('Failed to get completed goals count:', error);
            document.getElementById('profile-completed-goals').textContent = '0';
        }
    }

    // Method to update profile (could be extended with edit functionality)
    async updateProfile(updates) {
        try {
            const updatedUser = await api.updateProfile(updates);
            this.user = updatedUser;
            auth.updateCurrentUser(updatedUser);
            this.render();
            notifications.success('Profile updated successfully!');
        } catch (error) {
            notifications.error('Failed to update profile');
        }
    }

    // Get user statistics for display
    async getUserStats() {
        try {
            const [goals, achievements] = await Promise.all([
                api.getGoals(),
                api.getUserAchievements()
            ]);

            const stats = {
                totalGoals: goals.length,
                activeGoals: goals.filter(g => g.status === 'ACTIVE').length,
                completedGoals: goals.filter(g => g.status === 'COMPLETED').length,
                totalSavings: goals.reduce((sum, g) => sum + (g.currentAmount || 0), 0),
                totalAchievements: achievements.length,
                totalPointsFromAchievements: achievements.reduce((sum, a) => sum + a.pointsEarned, 0)
            };

            return stats;
        } catch (error) {
            console.error('Failed to get user stats:', error);
            return null;
        }
    }

    // Format currency for display
    formatCurrency(amount) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    }
}

// Initialize profile manager
window.profile = new ProfileManager();
