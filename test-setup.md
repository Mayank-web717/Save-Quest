# Testing the Gamified Savings Tracker

## Prerequisites
- Java 17 or higher installed
- Maven 3.6+ installed
- Modern web browser

## Quick Start

### 1. Start the Backend
```bash
cd backend
mvn spring-boot:run
```

Or simply run the `start.bat` file from the project root.

### 2. Access the Frontend
Open `frontend/index.html` in your browser or use a local server.

### 3. Test the Application

#### Create an Account
1. Click "Sign Up" on the login screen
2. Fill in your details:
   - Username: testuser
   - Email: test@example.com
   - Password: password123
   - First Name: Test
   - Last Name: User

#### Create Your First Goal
1. After logging in, click "Create New Goal"
2. Fill in goal details:
   - Goal Name: "Emergency Fund"
   - Description: "Save for unexpected expenses"
   - Target Amount: 1000
   - Target Date: (select a future date)
   - Priority: High

#### Add Savings
1. Click "Add Savings" on your goal
2. Enter amount: 100
3. Description: "First deposit"
4. Submit

#### Check Your Progress
- View your dashboard for updated stats
- Check achievements section for any unlocked badges
- Look at the leaderboard to see your ranking

## API Endpoints for Testing

### Authentication
- POST `/api/auth/signup` - Create account
- POST `/api/auth/signin` - Login

### Goals
- GET `/api/goals` - Get user goals
- POST `/api/goals` - Create new goal
- POST `/api/goals/{id}/deposit` - Add savings

### User Data
- GET `/api/user/dashboard` - Get dashboard data
- GET `/api/user/achievements` - Get user achievements
- GET `/api/user/leaderboard/points` - Get points leaderboard

## Database Access
- H2 Console: http://localhost:8080/api/h2-console
- JDBC URL: jdbc:h2:mem:savingsdb
- Username: sa
- Password: password

## Expected Behavior

### Gamification Features
1. **Points System**: Earn points for each dollar saved
2. **Achievements**: Unlock badges for milestones
3. **Streaks**: Build consecutive day streaks
4. **Leaderboard**: Compete with other users

### Sample Achievements to Unlock
- "First Dollar" - Save your first dollar (10 points)
- "Century Saver" - Save $100 (50 points)
- "Streak Starter" - Maintain 3-day streak (15 points)

### UI Features
- Responsive design works on mobile and desktop
- Real-time notifications for actions
- Smooth animations and transitions
- Modern gradient design with glassmorphism effects

## Troubleshooting

### Backend Issues
- Ensure Java 17+ is installed: `java -version`
- Check Maven installation: `mvn -version`
- Verify port 8080 is available

### Frontend Issues
- Use a local server instead of file:// protocol
- Check browser console for JavaScript errors
- Ensure backend is running before testing frontend

### CORS Issues
- Backend is configured to allow localhost origins
- If using different ports, update `application.yml`

## Next Steps
- Add more achievement types
- Implement goal categories
- Add data export features
- Create mobile app version
- Add social sharing features
