// Achievements Management
class AchievementsManager {
    constructor() {
        this.userAchievements = [];
        this.allAchievements = [];
    }

    async load() {
        try {
            this.userAchievements = await api.getUserAchievements();
            this.render();
        } catch (error) {
            console.error('Failed to load achievements:', error);
            notifications.error('Failed to load achievements');
        }
    }

    render() {
        const container = document.getElementById('achievements-container');
        
        if (this.userAchievements.length === 0) {
            container.innerHTML = `
                <div style="grid-column: 1 / -1; text-align: center; padding: 4rem 2rem; color: white;">
                    <i class="fas fa-trophy" style="font-size: 4rem; margin-bottom: 2rem; opacity: 0.7;"></i>
                    <h2 style="margin-bottom: 1rem;">No Achievements Yet</h2>
                    <p style="margin-bottom: 2rem; opacity: 0.9;">Start saving money to unlock your first achievements and earn points!</p>
                    <button class="btn btn-primary" onclick="app.showSection('goals')">
                        <i class="fas fa-bullseye"></i> Create Your First Goal
                    </button>
                </div>
            `;
            return;
        }

        // Group achievements by category
        const achievementsByCategory = this.groupAchievementsByCategory();
        
        let html = '';
        for (const [category, achievements] of Object.entries(achievementsByCategory)) {
            html += `
                <div style="grid-column: 1 / -1; margin: 2rem 0 1rem 0;">
                    <h2 style="color: white; text-align: center; margin-bottom: 1rem;">
                        ${this.formatCategoryName(category)}
                    </h2>
                </div>
            `;
            html += achievements.map(userAchievement => this.createAchievementCard(userAchievement)).join('');
        }

        container.innerHTML = html;
    }

    groupAchievementsByCategory() {
        const grouped = {};
        
        this.userAchievements.forEach(userAchievement => {
            const category = userAchievement.achievement.category;
            if (!grouped[category]) {
                grouped[category] = [];
            }
            grouped[category].push(userAchievement);
        });

        // Sort achievements within each category by earned date (newest first)
        Object.keys(grouped).forEach(category => {
            grouped[category].sort((a, b) => new Date(b.earnedAt) - new Date(a.earnedAt));
        });

        return grouped;
    }

    createAchievementCard(userAchievement) {
        const achievement = userAchievement.achievement;
        const badgeIcon = this.getBadgeIcon(achievement.badgeType);
        const badgeColor = this.getBadgeColor(achievement.badgeType);

        return `
            <div class="achievement-card earned">
                <div class="achievement-icon" style="background: ${badgeColor};">
                    <i class="${badgeIcon}"></i>
                </div>
                <h3 class="achievement-name">${achievement.name}</h3>
                <p class="achievement-description">${achievement.description}</p>
                <div class="achievement-details">
                    <div class="achievement-badge" style="background: rgba(255,255,255,0.2); padding: 0.5rem 1rem; border-radius: 20px; margin: 1rem 0;">
                        <span style="font-weight: 600; text-transform: uppercase; font-size: 0.8rem;">
                            ${achievement.badgeType} BADGE
                        </span>
                    </div>
                    <div class="achievement-points" style="font-size: 1.1rem;">
                        <i class="fas fa-coins"></i> +${achievement.points} Points
                    </div>
                    <div style="margin-top: 1rem; font-size: 0.9rem; opacity: 0.9;">
                        Earned on ${this.formatDate(userAchievement.earnedAt)}
                    </div>
                </div>
            </div>
        `;
    }

    getBadgeIcon(badgeType) {
        const icons = {
            BRONZE: 'fas fa-medal',
            SILVER: 'fas fa-award',
            GOLD: 'fas fa-trophy',
            PLATINUM: 'fas fa-crown',
            DIAMOND: 'fas fa-gem'
        };
        return icons[badgeType] || 'fas fa-star';
    }

    getBadgeColor(badgeType) {
        const colors = {
            BRONZE: 'linear-gradient(135deg, #cd7f32, #b8860b)',
            SILVER: 'linear-gradient(135deg, #c0c0c0, #a8a8a8)',
            GOLD: 'linear-gradient(135deg, #ffd700, #ffb300)',
            PLATINUM: 'linear-gradient(135deg, #e5e4e2, #d3d3d3)',
            DIAMOND: 'linear-gradient(135deg, #b9f2ff, #00bcd4)'
        };
        return colors[badgeType] || 'linear-gradient(135deg, #667eea, #764ba2)';
    }

    formatCategoryName(category) {
        const names = {
            SAVINGS_AMOUNT: 'Savings Milestones',
            GOAL_COMPLETION: 'Goal Achievements',
            STREAK: 'Consistency Streaks',
            CONSISTENCY: 'Regular Saver',
            MILESTONE: 'Point Milestones',
            CHALLENGE: 'Special Challenges'
        };
        return names[category] || category.replace('_', ' ');
    }

    formatDate(dateString) {
        return new Date(dateString).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        });
    }

    // Get achievement statistics
    getStats() {
        const stats = {
            total: this.userAchievements.length,
            totalPoints: this.userAchievements.reduce((sum, ua) => sum + ua.pointsEarned, 0),
            byBadgeType: {},
            byCategory: {}
        };

        this.userAchievements.forEach(userAchievement => {
            const achievement = userAchievement.achievement;
            
            // Count by badge type
            stats.byBadgeType[achievement.badgeType] = (stats.byBadgeType[achievement.badgeType] || 0) + 1;
            
            // Count by category
            stats.byCategory[achievement.category] = (stats.byCategory[achievement.category] || 0) + 1;
        });

        return stats;
    }
}

// Initialize achievements manager
window.achievements = new AchievementsManager();
