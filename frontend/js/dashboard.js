// Dashboard Management
class DashboardManager {
    constructor() {
        this.data = null;
        this.setupEventListeners();
    }

    setupEventListeners() {
        document.getElementById('add-goal-btn').addEventListener('click', () => {
            goals.showCreateModal();
        });
    }

    async load() {
        try {
            this.data = await api.getDashboard();
            this.render();
        } catch (error) {
            console.error('Failed to load dashboard:', error);
            notifications.error('Failed to load dashboard data');
        }
    }

    render() {
        if (!this.data) return;

        this.updateStats();
        this.renderActiveGoals();
        this.renderRecentAchievements();
    }

    updateStats() {
        const { user, totalSavings, activeGoals, completedGoals, recentAchievements } = this.data;

        // Update stat cards
        document.getElementById('total-savings').textContent = this.formatCurrency(totalSavings || 0);
        document.getElementById('active-goals').textContent = activeGoals?.length || 0;
        document.getElementById('total-achievements').textContent = recentAchievements?.length || 0;
        document.getElementById('current-streak').textContent = user?.currentStreak || 0;

        // Update navbar user info
        if (user) {
            auth.updateCurrentUser({
                totalPoints: user.totalPoints,
                currentStreak: user.currentStreak
            });
        }
    }

    renderActiveGoals() {
        const container = document.getElementById('active-goals-list');
        const activeGoals = this.data.activeGoals || [];

        if (activeGoals.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 2rem; color: #666;">
                    <i class="fas fa-bullseye" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                    <p>No active goals yet. Create your first savings goal to get started!</p>
                </div>
            `;
            return;
        }

        container.innerHTML = activeGoals.map(goal => this.createGoalCard(goal, true)).join('');
    }

    renderRecentAchievements() {
        const container = document.getElementById('recent-achievements-list');
        const achievements = this.data.recentAchievements || [];

        if (achievements.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 2rem; color: #666;">
                    <i class="fas fa-trophy" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                    <p>No achievements yet. Start saving to unlock your first badge!</p>
                </div>
            `;
            return;
        }

        container.innerHTML = achievements.slice(0, 5).map(userAchievement => {
            const achievement = userAchievement.achievement;
            return `
                <div class="achievement-item" style="display: flex; align-items: center; padding: 1rem; border-bottom: 1px solid #f0f0f0;">
                    <div class="achievement-icon" style="width: 50px; height: 50px; background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: white; margin-right: 1rem;">
                        <i class="fas fa-trophy"></i>
                    </div>
                    <div style="flex: 1;">
                        <h4 style="margin: 0 0 0.25rem 0; color: #333;">${achievement.name}</h4>
                        <p style="margin: 0; color: #666; font-size: 0.9rem;">${achievement.description}</p>
                        <small style="color: #667eea; font-weight: 600;">+${achievement.points} points</small>
                    </div>
                    <div style="color: #666; font-size: 0.8rem;">
                        ${this.formatDate(userAchievement.earnedAt)}
                    </div>
                </div>
            `;
        }).join('');
    }

    createGoalCard(goal, compact = false) {
        const progress = goal.targetAmount > 0 ? (goal.currentAmount / goal.targetAmount * 100) : 0;
        const progressClass = progress >= 100 ? 'completed' : '';

        if (compact) {
            return `
                <div class="goal-item" style="padding: 1rem; border-bottom: 1px solid #f0f0f0; cursor: pointer;" onclick="app.showSection('goals')">
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
                        <h4 style="margin: 0; color: #333;">${goal.goalName}</h4>
                        <span class="goal-priority priority-${goal.priority.toLowerCase()}">${goal.priority}</span>
                    </div>
                    <div style="margin-bottom: 0.5rem;">
                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                            <span style="font-size: 0.9rem; color: #666;">Progress</span>
                            <span style="font-size: 0.9rem; font-weight: 600;">${this.formatCurrency(goal.currentAmount)} / ${this.formatCurrency(goal.targetAmount)}</span>
                        </div>
                        <div class="progress-bar">
                            <div class="progress-fill" style="width: ${Math.min(progress, 100)}%"></div>
                        </div>
                    </div>
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span style="font-size: 0.8rem; color: #666;">Due: ${this.formatDate(goal.targetDate)}</span>
                        <span style="font-size: 0.9rem; font-weight: 600; color: #667eea;">${progress.toFixed(1)}%</span>
                    </div>
                </div>
            `;
        }

        return `
            <div class="goal-card ${progressClass}">
                <div class="goal-header">
                    <div>
                        <h3 class="goal-title">${goal.goalName}</h3>
                        <p class="goal-description">${goal.description || 'No description'}</p>
                    </div>
                    <span class="goal-priority priority-${goal.priority.toLowerCase()}">${goal.priority}</span>
                </div>
                
                <div class="goal-progress">
                    <div class="progress-info">
                        <span>${this.formatCurrency(goal.currentAmount)}</span>
                        <span>${this.formatCurrency(goal.targetAmount)}</span>
                    </div>
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: ${Math.min(progress, 100)}%"></div>
                    </div>
                    <div style="text-align: center; margin-top: 0.5rem;">
                        <span style="font-weight: 600; color: #667eea;">${progress.toFixed(1)}% Complete</span>
                    </div>
                </div>

                <div style="display: flex; justify-content: space-between; align-items: center; margin: 1rem 0;">
                    <span style="color: #666;">Target Date:</span>
                    <span style="font-weight: 600;">${this.formatDate(goal.targetDate)}</span>
                </div>

                <div class="goal-actions">
                    <button class="btn btn-primary btn-small" onclick="goals.showTransactionModal(${goal.id}, 'deposit')">
                        <i class="fas fa-plus"></i> Add Savings
                    </button>
                    <button class="btn btn-secondary btn-small" onclick="goals.showEditModal(${goal.id})">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                </div>
            </div>
        `;
    }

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
}

// Initialize dashboard
window.dashboard = new DashboardManager();
