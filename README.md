````markdown
# Gamified Savings Tracker

A Java Swing desktop application that helps users build healthy saving habits through gamification techniques including challenges, rewards, badges, progress tracking, and streaks.

## Quick Start

1. Run the application:
   ```bash
   cd backend
   mvn clean compile exec:java
   ```

The application window will open automatically.

## Features

- 🎯 **Savings Goals**: Set and track multiple savings goals
- 🏆 **Achievements & Badges**: Earn rewards for reaching milestones
- 📊 **Progress Tracking**: Visual dashboards and real-time updates
- 🔥 **Streak System**: Maintain saving streaks for bonus points
- 💰 **Points System**: Gamified scoring for motivation
- 📱 **Responsive Design**: Works on desktop and mobile devices

## Tech Stack

### Technology Stack
- Java 17+
- Swing GUI with FlatLaf modern look and feel
- JFreeChart for data visualization
- MySQL Database for data persistence
- Hibernate ORM for database operations

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0 or higher

### Running the Application

1. **Build and Run**:
   ```bash
   cd backend
   mvn clean compile exec:java
   ```

2. **Using the Application**:
   - Login with your credentials
   - Set up savings goals
   - Track your progress
   - Earn achievements
   - View statistics and charts

## Project Structure

```
APP_Project/
├── backend/                 # Java Swing application
│   ├── src/main/java/      # Java source code
│   │   └── com/gamifiedsavings/
│   │       ├── model/      # Data models
│   │       ├── swing/      # Swing UI components
│   │       ├── service/    # Business logic
│   │       └── repository/ # Data access
│   ├── src/main/resources/ # Configuration files
│   └── pom.xml            # Maven dependencies
└── README.md              # This file
```

## Development Notes

- Uses MySQL database for data persistence (default configuration: localhost:3306/savingsdb)
- Modern Swing UI with FlatLaf look and feel
- JFreeChart for data visualization
- Hibernate for ORM

## Troubleshooting

1. **Application Won't Start**:
   - Check Java version (`java -version`)
   - Try `mvn clean install` before running
   - Verify MySQL is running and accessible
   - Check MySQL credentials in application.yml
   - Ensure database 'savingsdb' exists or user has rights to create it

2. **UI Issues**:
   - Check Java version supports Swing
   - Verify FlatLaf theme compatibility
   - Ensure enough screen resolution

