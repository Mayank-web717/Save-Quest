// Leaderboard Management
class LeaderboardManager {
    constructor() {
        this.currentTab = 'points';
        this.setupEventListeners();
    }

    setupEventListeners() {
        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const tab = btn.dataset.tab;
                this.switchTab(tab);
            });
        });
    }

    async load() {
        await this.loadLeaderboard(this.currentTab);
    }

    switchTab(tab) {
        this.currentTab = tab;
        
        // Update tab buttons
        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.tab === tab);
        });
        
        // Load new data
        this.loadLeaderboard(tab);
    }

    async loadLeaderboard(type) {
        try {
            const data = await api.getLeaderboard(type);
            this.render(data, type);
        } catch (error) {
            console.error('Failed to load leaderboard:', error);
            notifications.error('Failed to load leaderboard');
        }
    }

    render(users, type) {
        const container = document.getElementById('leaderboard-container');
        const currentUser = auth.getCurrentUser();
        
        if (!users || users.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 4rem 2rem; color: #666;">
                    <i class="fas fa-crown" style="font-size: 4rem; margin-bottom: 2rem; opacity: 0.3;"></i>
                    <h3 style="margin-bottom: 1rem;">No Rankings Yet</h3>
                    <p>Be the first to start saving and climb the leaderboard!</p>
                </div>
            `;
            return;
        }

        const html = users.map((user, index) => {
            const rank = index + 1;
            const isCurrentUser = currentUser && user.id === currentUser.id;
            const score = type === 'points' ? user.totalPoints : user.longestStreak;
            const scoreLabel = type === 'points' ? 'points' : 'day streak';

            return `
                <div class="leaderboard-item ${isCurrentUser ? 'current-user' : ''}" style="${isCurrentUser ? 'background: rgba(102, 126, 234, 0.1); border-left: 4px solid #667eea;' : ''}">
                    <div class="rank ${this.getRankClass(rank)}">${this.getRankDisplay(rank)}</div>
                    <div class="user-info">
                        <div class="username" style="${isCurrentUser ? 'color: #667eea; font-weight: 700;' : ''}">
                            ${this.getDisplayName(user)}
                            ${isCurrentUser ? '<span style="font-size: 0.8rem; margin-left: 0.5rem;">(You)</span>' : ''}
                        </div>
                        <div class="user-stats">
                            ${type === 'points' ? 
                                `${user.currentStreak} day streak • ${this.getAchievementCount(user)} achievements` :
                                `${user.totalPoints} points • ${this.getAchievementCount(user)} achievements`
                            }
                        </div>
                    </div>
                    <div class="score">
                        ${score.toLocaleString()} ${scoreLabel}
                    </div>
                </div>
            `;
        }).join('');

        container.innerHTML = html;
    }

    getRankClass(rank) {
        if (rank === 1) return 'first';
        if (rank === 2) return 'second';
        if (rank === 3) return 'third';
        return '';
    }

    getRankDisplay(rank) {
        if (rank === 1) return '🥇';
        if (rank === 2) return '🥈';
        if (rank === 3) return '🥉';
        return `#${rank}`;
    }

    getDisplayName(user) {
        if (user.firstName && user.lastName) {
            return `${user.firstName} ${user.lastName}`;
        }
        return user.username;
    }

    getAchievementCount(user) {
        // This would ideally come from the API, but for now we'll show a placeholder
        return Math.floor(Math.random() * 10); // Placeholder
    }

    // Get current user's position in leaderboard
    async getCurrentUserRank(type = 'points') {
        try {
            const leaderboard = await api.getLeaderboard(type);
            const currentUser = auth.getCurrentUser();
            
            if (!currentUser) return null;
            
            const userIndex = leaderboard.findIndex(user => user.id === currentUser.id);
            return userIndex >= 0 ? userIndex + 1 : null;
        } catch (error) {
            console.error('Failed to get user rank:', error);
            return null;
        }
    }
}

// Add current user highlighting styles
const leaderboardStyles = document.createElement('style');
leaderboardStyles.textContent = `
    .leaderboard-item.current-user {
        position: relative;
        animation: pulse 2s infinite;
    }
    
    @keyframes pulse {
        0% { box-shadow: 0 0 0 0 rgba(102, 126, 234, 0.4); }
        70% { box-shadow: 0 0 0 10px rgba(102, 126, 234, 0); }
        100% { box-shadow: 0 0 0 0 rgba(102, 126, 234, 0); }
    }
    
    .rank.first { font-size: 2rem; }
    .rank.second { font-size: 1.8rem; }
    .rank.third { font-size: 1.6rem; }
`;
document.head.appendChild(leaderboardStyles);

// Initialize leaderboard manager
window.leaderboard = new LeaderboardManager();
