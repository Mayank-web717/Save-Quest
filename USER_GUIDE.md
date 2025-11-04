# Gamified Savings Tracker - User Guide

## Getting Started

### Starting the Application

**Option 1: Using the batch file**
```bash
start-swing-client.bat
```

**Option 2: Using Maven**
```bash
cd backend
mvn clean compile exec:java
```

**Option 3: Using the test script**
```bash
test-swing-app.bat
```

## Features Overview

### 1. Login & Registration

**First Time Users:**
1. Click "Register" button
2. Enter username (minimum 3 characters)
3. Enter password (minimum 6 characters)
4. Click "Register"
5. Login with your new credentials

**Returning Users:**
1. Enter your username
2. Enter your password
3. Click "Login" or press Enter

### 2. Dashboard 🏠

The dashboard is your home screen showing:

**Statistics Cards:**
- **Total Points:** Your gamification score
- **Current Streak:** Days of consecutive saving
- **Active Goals:** Number of goals in progress
- **Achievements:** Badges you've earned

**Charts:**
- **Savings by Goal:** Bar chart comparing current vs target amounts
- **Goals Status:** Pie chart showing completed, active, and paused goals

**Auto-Refresh:**
- Dashboard automatically updates when you:
  - Add a new goal
  - Add savings to a goal
  - Switch back to the dashboard

### 3. Goals 🎯

**Creating a Goal:**
1. Click "Add New Goal"
2. Fill in the form:
   - **Goal Name:** e.g., "Emergency Fund"
   - **Target Amount:** e.g., 5000
   - **Months to Complete:** e.g., 6
   - **Description:** Optional details
3. Click "Save"

**Adding Savings:**
1. Find your goal in the list
2. Click "Add Savings"
3. Enter the amount
4. Add a description (optional)
5. Click "Save"

**Goal Card Information:**
- Progress bar showing percentage complete
- Current amount vs target amount
- Days remaining until target date
- Status indicator

**Goal Completion:**
- When you reach your target, you'll see a congratulations message
- Goal status automatically updates to "COMPLETED"
- Dashboard reflects the change immediately

### 4. Achievements 🏆

View your earned achievements and locked achievements:

**Achievement Types:**
- **First Saver:** Save your first dollar (Bronze)
- **Century Club:** Save $100 (Silver)
- **Goal Getter:** Complete your first goal (Gold)
- **Streak Master:** Maintain a 7-day streak (Fire)

**Visual Indicators:**
- Unlocked achievements are shown in full color
- Locked achievements appear grayed out
- Each achievement shows its description and status

### 5. Statistics 📈

Comprehensive view of your savings journey:

**Overview Section:**
- Total Saved across all goals
- Total number of goals
- Active goals count
- Overall progress percentage

**Goals Breakdown:**
- Individual progress bars for each goal
- Current vs target amounts
- Visual progress indicators

**Savings Trend:**
- Bar chart showing savings growth over time
- Month-by-month comparison

**Recent Activity:**
- List of your recent goals
- Amount saved per goal
- Current status of each goal

### 6. Settings ⚙️

Manage your account settings:
- Update profile information
- Change password
- Adjust preferences
- View account details

## Tips for Success

### Maximizing Your Savings:

1. **Set Realistic Goals**
   - Start with achievable targets
   - Break large goals into smaller milestones

2. **Regular Contributions**
   - Add savings consistently
   - Build your streak for bonus points

3. **Track Progress**
   - Check dashboard regularly
   - Use statistics to identify trends

4. **Celebrate Milestones**
   - Acknowledge completed goals
   - Earn achievements for motivation

### Understanding the Gamification:

**Points System:**
- Earn points for every dollar saved
- Bonus points for completing goals
- Achievement points add to your total

**Streaks:**
- Save consistently to build streaks
- Longer streaks = more motivation
- Track your best streak

**Achievements:**
- Unlock badges by reaching milestones
- Each achievement has specific requirements
- Collect them all!

## Troubleshooting

### Application Won't Start
1. Check Java version: `java -version` (need Java 17+)
2. Check Maven: `mvn -version`
3. Try: `mvn clean install` then restart

### Database Connection Issues
1. Ensure MySQL is running
2. Check credentials in `hibernate.cfg.xml`
3. Verify database `savingsdb` exists or user has create rights

### Dashboard Not Updating
1. Switch to another panel and back
2. The dashboard auto-refreshes on navigation
3. Try logging out and back in

### Goals Not Showing
1. Ensure you're logged in
2. Check if you've created any goals
3. Try refreshing by switching panels

## Keyboard Shortcuts

- **Enter:** Submit login form
- **Tab:** Navigate between fields
- **Esc:** Close dialogs (in most cases)

## Data Management

### Your Data is Stored:
- Locally in MySQL database
- All goals and progress are saved
- Login credentials are encrypted
- Data persists between sessions

### Privacy:
- Your data is stored locally
- No external data transmission
- Secure password hashing (BCrypt)

## Best Practices

### Goal Setting:
1. Be specific with goal names
2. Set realistic target dates
3. Add descriptions for context
4. Review and adjust as needed

### Saving Habits:
1. Add savings regularly
2. Track small wins
3. Celebrate progress
4. Stay consistent

### Using Statistics:
1. Review weekly progress
2. Identify saving patterns
3. Adjust goals based on trends
4. Use insights for planning

## Support

### Common Questions:

**Q: How do I delete a goal?**
A: Currently, goals can be paused but not deleted. This preserves your history.

**Q: Can I edit a goal after creating it?**
A: Yes, use the "Edit" button on the goal card.

**Q: What happens when I complete a goal?**
A: You'll see a congratulations message, earn points, and the goal status updates.

**Q: How are achievements unlocked?**
A: Achievements unlock automatically when you meet their requirements.

**Q: Can I export my data?**
A: Data export feature is planned for a future update.

## Updates and Features

### Current Version: 1.0.0

**Included Features:**
- User authentication
- Goal management
- Progress tracking
- Real-time dashboard
- Comprehensive statistics
- Achievement system
- Gamification elements

### Planned Features:
- Achievement auto-unlock
- Data export (CSV/PDF)
- Goal categories
- Custom themes
- Mobile companion app
- Social features

## Getting Help

If you encounter issues:
1. Check this user guide
2. Review the troubleshooting section
3. Check the console for error messages
4. Refer to `FIXES_APPLIED.md` for technical details

## Feedback

We'd love to hear from you! Your feedback helps improve the application.

---

**Happy Saving! 💰**

Remember: Every dollar saved is a step toward your financial goals!
