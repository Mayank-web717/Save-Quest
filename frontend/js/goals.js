// Goals Management
class GoalsManager {
    constructor() {
        this.goals = [];
        this.currentGoalId = null;
        this.setupEventListeners();
    }

    setupEventListeners() {
        // Goal creation/editing
        document.getElementById('create-goal-btn').addEventListener('click', () => this.showCreateModal());
        document.getElementById('goal-form').addEventListener('submit', (e) => this.handleGoalSubmit(e));
        document.getElementById('close-goal-modal').addEventListener('click', () => this.hideGoalModal());
        document.getElementById('cancel-goal').addEventListener('click', () => this.hideGoalModal());

        // Transaction modal
        document.getElementById('transaction-form').addEventListener('submit', (e) => this.handleTransactionSubmit(e));
        document.getElementById('close-transaction-modal').addEventListener('click', () => this.hideTransactionModal());
        document.getElementById('cancel-transaction').addEventListener('click', () => this.hideTransactionModal());

        // Set minimum date to today
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('goal-date').setAttribute('min', today);
    }

    async load() {
        try {
            this.goals = await api.getGoals();
            this.render();
        } catch (error) {
            console.error('Failed to load goals:', error);
            notifications.error('Failed to load goals');
        }
    }

    render() {
        const container = document.getElementById('goals-container');
        
        if (this.goals.length === 0) {
            container.innerHTML = `
                <div style="grid-column: 1 / -1; text-align: center; padding: 4rem 2rem; color: white;">
                    <i class="fas fa-bullseye" style="font-size: 4rem; margin-bottom: 2rem; opacity: 0.7;"></i>
                    <h2 style="margin-bottom: 1rem;">No Savings Goals Yet</h2>
                    <p style="margin-bottom: 2rem; opacity: 0.9;">Create your first savings goal to start your financial journey!</p>
                    <button class="btn btn-primary" onclick="goals.showCreateModal()">
                        <i class="fas fa-plus"></i> Create Your First Goal
                    </button>
                </div>
            `;
            return;
        }

        container.innerHTML = this.goals.map(goal => this.createGoalCard(goal)).join('');
    }

    createGoalCard(goal) {
        const progress = goal.targetAmount > 0 ? (goal.currentAmount / goal.targetAmount * 100) : 0;
        const isCompleted = progress >= 100;
        const daysLeft = this.calculateDaysLeft(goal.targetDate);

        return `
            <div class="goal-card ${isCompleted ? 'completed' : ''}">
                <div class="goal-header">
                    <div>
                        <h3 class="goal-title">${goal.goalName}</h3>
                        <p class="goal-description">${goal.description || 'No description provided'}</p>
                    </div>
                    <div style="display: flex; flex-direction: column; align-items: flex-end; gap: 0.5rem;">
                        <span class="goal-priority priority-${goal.priority.toLowerCase()}">${goal.priority}</span>
                        <span class="goal-status status-${goal.status.toLowerCase()}">${goal.status}</span>
                    </div>
                </div>
                
                <div class="goal-progress">
                    <div class="progress-info">
                        <span style="font-weight: 600;">${this.formatCurrency(goal.currentAmount)}</span>
                        <span>${this.formatCurrency(goal.targetAmount)}</span>
                    </div>
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: ${Math.min(progress, 100)}%"></div>
                    </div>
                    <div style="display: flex; justify-content: space-between; margin-top: 0.5rem;">
                        <span style="font-size: 0.9rem; color: #666;">
                            ${this.formatCurrency(goal.targetAmount - goal.currentAmount)} remaining
                        </span>
                        <span style="font-weight: 600; color: #667eea;">${progress.toFixed(1)}%</span>
                    </div>
                </div>

                <div class="goal-details">
                    <div style="display: flex; justify-content: space-between; margin: 1rem 0;">
                        <span style="color: #666;">Target Date:</span>
                        <span style="font-weight: 600;">${this.formatDate(goal.targetDate)}</span>
                    </div>
                    <div style="display: flex; justify-content: space-between; margin: 1rem 0;">
                        <span style="color: #666;">Days Left:</span>
                        <span style="font-weight: 600; color: ${daysLeft < 0 ? '#ff6b6b' : daysLeft < 30 ? '#ff9800' : '#4caf50'};">
                            ${daysLeft < 0 ? 'Overdue' : `${daysLeft} days`}
                        </span>
                    </div>
                </div>

                <div class="goal-actions">
                    <button class="btn btn-primary btn-small" onclick="goals.showTransactionModal(${goal.id}, 'deposit')" ${isCompleted ? 'disabled' : ''}>
                        <i class="fas fa-plus"></i> Add Savings
                    </button>
                    <button class="btn btn-secondary btn-small" onclick="goals.showTransactionModal(${goal.id}, 'withdraw')" ${goal.currentAmount <= 0 ? 'disabled' : ''}>
                        <i class="fas fa-minus"></i> Withdraw
                    </button>
                    <button class="btn btn-secondary btn-small" onclick="goals.showEditModal(${goal.id})">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-secondary btn-small" onclick="goals.deleteGoal(${goal.id})" style="color: #ff6b6b;">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `;
    }

    showCreateModal() {
        this.currentGoalId = null;
        document.getElementById('goal-modal-title').textContent = 'Create New Goal';
        document.getElementById('goal-form').reset();
        document.getElementById('goal-modal').classList.add('active');
    }

    async showEditModal(goalId) {
        try {
            const goal = await api.getGoal(goalId);
            this.currentGoalId = goalId;
            
            document.getElementById('goal-modal-title').textContent = 'Edit Goal';
            document.getElementById('goal-name').value = goal.goalName;
            document.getElementById('goal-description').value = goal.description || '';
            document.getElementById('goal-amount').value = goal.targetAmount;
            document.getElementById('goal-date').value = goal.targetDate;
            document.getElementById('goal-priority').value = goal.priority;
            
            document.getElementById('goal-modal').classList.add('active');
        } catch (error) {
            notifications.error('Failed to load goal details');
        }
    }

    hideGoalModal() {
        document.getElementById('goal-modal').classList.remove('active');
        this.currentGoalId = null;
    }

    async handleGoalSubmit(e) {
        e.preventDefault();
        
        const goalData = {
            goalName: document.getElementById('goal-name').value,
            description: document.getElementById('goal-description').value,
            targetAmount: parseFloat(document.getElementById('goal-amount').value),
            targetDate: document.getElementById('goal-date').value,
            priority: document.getElementById('goal-priority').value
        };

        try {
            if (this.currentGoalId) {
                await api.updateGoal(this.currentGoalId, goalData);
                notifications.success('Goal updated successfully!');
            } else {
                await api.createGoal(goalData);
                notifications.success('Goal created successfully!');
            }
            
            this.hideGoalModal();
            this.load();
            dashboard.load(); // Refresh dashboard
        } catch (error) {
            notifications.error(error.message);
        }
    }

    showTransactionModal(goalId, type) {
        this.currentGoalId = goalId;
        this.transactionType = type;
        
        const title = type === 'deposit' ? 'Add Savings' : 'Withdraw Savings';
        document.getElementById('transaction-modal-title').textContent = title;
        document.getElementById('transaction-form').reset();
        document.getElementById('transaction-modal').classList.add('active');
    }

    hideTransactionModal() {
        document.getElementById('transaction-modal').classList.remove('active');
        this.currentGoalId = null;
        this.transactionType = null;
    }

    async handleTransactionSubmit(e) {
        e.preventDefault();
        
        const amount = parseFloat(document.getElementById('transaction-amount').value);
        const description = document.getElementById('transaction-description').value;

        try {
            if (this.transactionType === 'deposit') {
                await api.addSavings(this.currentGoalId, amount, description);
                notifications.success(`Added ${this.formatCurrency(amount)} to your goal!`);
            } else {
                await api.withdrawSavings(this.currentGoalId, amount, description);
                notifications.success(`Withdrew ${this.formatCurrency(amount)} from your goal`);
            }
            
            this.hideTransactionModal();
            this.load();
            dashboard.load(); // Refresh dashboard
        } catch (error) {
            notifications.error(error.message);
        }
    }

    async deleteGoal(goalId) {
        if (!confirm('Are you sure you want to delete this goal? This action cannot be undone.')) {
            return;
        }

        try {
            await api.deleteGoal(goalId);
            notifications.success('Goal deleted successfully');
            this.load();
            dashboard.load(); // Refresh dashboard
        } catch (error) {
            notifications.error('Failed to delete goal');
        }
    }

    calculateDaysLeft(targetDate) {
        const target = new Date(targetDate);
        const today = new Date();
        const diffTime = target - today;
        return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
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

// Add status styles
const statusStyles = document.createElement('style');
statusStyles.textContent = `
    .goal-status {
        padding: 0.25rem 0.75rem;
        border-radius: 20px;
        font-size: 0.8rem;
        font-weight: 600;
        text-transform: uppercase;
    }
    .status-active { background: #e8f5e8; color: #2e7d32; }
    .status-completed { background: #e3f2fd; color: #1976d2; }
    .status-paused { background: #fff3e0; color: #f57c00; }
    .status-cancelled { background: #ffebee; color: #d32f2f; }
`;
document.head.appendChild(statusStyles);

// Initialize goals manager
window.goals = new GoalsManager();
