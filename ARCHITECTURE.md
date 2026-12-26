# Krikbuzz Live – Project Architecture

## 1. Project Overview

Krikbuzz Live is a web-based cricket application developed using Java, MySQL, HTML, CSS and JavaScript.

The application provides live cricket scores, ball-by-ball updates, match predictions, a leaderboard, fan chat and AI-powered match assistance.

## 2. Technologies Used

| Component | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java Servlets |
| Database | MySQL |
| Connectivity | JDBC |
| Real-Time Communication | WebSocket |
| AI Integration | Google Gemini API |
| Password Security | BCrypt |
| Server | Apache Tomcat 9 |
| Build Tool | Maven |
| Deployment | Railway |

## 3. System Architecture

The application follows a client-server architecture.

### Architecture Diagram

```mermaid
flowchart TD
    A[Users / Browser] --> B[Frontend HTML CSS JavaScript]
    B -->|HTTP Requests| C[Java Servlets]
    B <-->|WebSocket| D[WebSocket Hub]
    C --> E[JDBC]
    E --> F[(MySQL Database)]
    G[Java Match Simulator] --> F
    G --> D
    C <--> H[Google Gemini API]
    D -->|Live Score Updates| B
```

### Frontend
The frontend provides the user interface for live scores, ball updates, registration, login, predictions, leaderboard, fan chat and AI assistance.

### Backend
Java Servlets handle registration, authentication, match information, predictions, leaderboard data, chat messages and AI-related requests.

### Database
MySQL stores user details, match information, ball records, predictions and chat messages. JDBC connects the Java backend with MySQL.

### Match Simulator
A Java-based simulator generates cricket ball events, updates match scores and wickets, and saves ball-by-ball records in MySQL.

### WebSocket
WebSocket provides real-time communication between the server and connected browsers. It distributes live match updates without requiring users to refresh the page.

### AI Integration
Google Gemini API is used for match-related question answering, AI-generated commentary and chat moderation.

## 4. Main Application Modules

1. **User Management:** Registration, login and logout.
2. **Live Match:** Displays current scores and ball-by-ball updates.
3. **Match Simulator:** Generates automatic cricket match events.
4. **Prediction:** Allows users to predict the winning team.
5. **Leaderboard:** Displays rankings based on prediction points.
6. **Fan Chat:** Allows users to send and receive messages.
7. **AI Assistance:** Provides match-related answers and AI-powered features.

## 5. Database Design

The application uses five MySQL tables.

### 5.1 Users

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| name | VARCHAR(100) | User name |
| email | VARCHAR(150) | Unique email |
| password | VARCHAR(255) | BCrypt hashed password |
| created_at | TIMESTAMP | Account creation time |

### 5.2 Matches

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| match_code | VARCHAR(100) | Match identifier |
| team1 | VARCHAR(100) | First team |
| team2 | VARCHAR(100) | Second team |
| team1_score | INT | First team score |
| team1_wickets | INT | First team wickets |
| team2_score | INT | Second team score |
| team2_wickets | INT | Second team wickets |
| status | VARCHAR(30) | Match status |
| winner | VARCHAR(50) | Winning team |

### 5.3 Balls

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| match_id | INT | Foreign key referencing matches.id |
| innings | INT | Innings number |
| over_number | INT | Over number |
| ball_number | INT | Ball number |
| runs | INT | Runs scored |
| is_wicket | TINYINT(1) | Wicket indicator |
| commentary | TEXT | Ball commentary |
| created_at | TIMESTAMP | Record creation time |

### 5.4 Predictions
