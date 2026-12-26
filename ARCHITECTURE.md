# Krikbuzz Live – Project Architecture

## 1. Project Overview

Krikbuzz Live is a web-based cricket application developed using Java, MySQL, HTML, CSS and JavaScript.

The application provides live cricket scores, ball-by-ball updates, match predictions, a leaderboard, fan chat and AI-powered match assistance.

The main objective is to provide cricket fans with an interactive platform where they can follow match updates and participate in match-related activities.

## 2. Technologies Used

| Component | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java Servlets |
| Database | MySQL |
| Database Connectivity | JDBC |
| Real-Time Communication | WebSocket |
| AI Integration | Google Gemini API |
| Password Security | BCrypt |
| Application Server | Apache Tomcat 9 |
| Build Tool | Maven |
| Deployment | Railway |

## 3. System Architecture

The application follows a client-server architecture.

### Architecture Diagram

```mermaid
flowchart TD
    A[Users / Browser] --> B[Frontend HTML CSS JavaScript]
    B -->|HTTP Requests| C[Java Servlets]
    B <-->|WebSocket Connection| D[WebSocket Hub]
    C --> E[JDBC]
    E --> F[(MySQL Database)]
    G[Java Match Simulator] --> F
    G --> D
    D -->|Live Match Updates| B
    C --> H[Google Gemini API]
    H --> C
```

### Frontend

The frontend provides the user interface for:
- Live scoreboard
- Ball-by-ball updates
- User registration and login
- Match predictions
- Leaderboard
- Fan chat
- Ask the Match AI

### Backend

Java Servlets handle application requests such as:
- User registration and authentication
- Match information
- Predictions
- Leaderboard data
- Fan chat
- AI-related requests

### Database

MySQL stores user information, match details, ball records, predictions and chat messages.

JDBC connects the Java backend with the database.

### Match Simulator

A Java-based simulator generates cricket ball events automatically.

It updates match scores, wickets and innings information and saves ball-by-ball records in MySQL.

### WebSocket

WebSocket provides real-time communication between the server and connected browsers.

It is used to distribute live match updates without requiring users to refresh the page.

### AI Integration

Google Gemini API supports:
- Match-related question answering
- AI-generated commentary
- Chat moderation

## 4. Main Application Modules

1. **User Management:** Registration, login and logout.
2. **Live Match:** Displays match scores and ball-by-ball updates.
3. **Match Simulator:** Generates automatic cricket match events.
4. **Prediction:** Allows users to predict the winning team.
5. **Leaderboard:** Displays rankings based on prediction points.
6. **Fan Chat:** Allows registered users to send match-related messages.
7. **AI Assistance:** Provides match-related answers and AI-powered features.

## 5. Database Design

The application uses five MySQL tables.

### 5.1 users

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key, auto-increment |
| name | VARCHAR(100) | User name |
| email | VARCHAR(150) | Unique email |
| password | VARCHAR(255) | BCrypt hashed password |
| created_at | TIMESTAMP | Account creation time |

### 5.2 matches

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

### 5.3 balls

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

### 5.4 predictions

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| user_id | INT | Foreign key referencing users.id |
| match_id | INT | Foreign key referencing matches.id |
| predicted_winner | VARCHAR(100) | Predicted winning team |
| points | INT | Points earned |

A unique constraint on `(user_id, match_id)` ensures that a user can submit only one prediction per match.

### 5.5 chat

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| user_id | INT | Foreign key referencing users.id |
| match_id | INT | Foreign key referencing matches.id |
| message | TEXT | Chat message |
| created_at | TIMESTAMP | Message creation time |

### Database Relationships

- One user can submit multiple predictions.
- One match can have multiple predictions.
- One match can contain multiple ball records.
- One user can send multiple chat messages.
- One match can contain multiple chat messages.

Foreign-key relationships:

```text
users.id
   |
   +---- predictions.user_id
   |
   +---- chat.user_id

matches.id
   |
   +---- balls.match_id
   |
   +---- predictions.match_id
   |
   +---- chat.match_id
```

## 6. Important Design Decisions and Trade-offs

| Design Decision | Reason | Trade-off |
|---|---|---|
| Java Servlets | Simple request handling using Java | Requires manual request and response management |
| JDBC | Direct control over SQL queries | Requires manual database connection and query handling |
| MySQL | Persistent storage for application data | Requires database configuration and maintenance |
| WebSocket | Supports real-time score updates | Requires connection management |
| BCrypt | Protects stored passwords using hashing | Password hashing requires additional processing |
| Match Simulator | Generates match events without depending on external cricket feeds | Simulated scores are not actual live cricket scores |
| Gemini API | Provides AI-based match assistance | Depends on API availability, quota and network connectivity |

## 7. AI Usage

Google Gemini API is integrated into the application for:

- Answering questions about the current match.
- Generating AI-based match commentary.
- Supporting chat moderation.

The AI receives relevant application information and generates responses based on the requested feature.

AI functionality depends on a valid API key and available API quota.

## 8. Deployment

The application is deployed on Railway.

- Application server: Apache Tomcat 9
- Backend: Java Servlets
- Database: Railway MySQL
- AI service: Google Gemini API

Live Application: https://krikbuzzlive-production-530be664.up.railway.app/

Source Code: https://github.com/ragipogula-nageswari/KrikbuzzLive

Sensitive configuration values are maintained using environment variables and are not included in the public repository.

## 9. Future Improvements

- Integrate real cricket data feeds.
- Improve instant fan chat updates.
- Add more cricket formats and player statistics.
- Improve AI response reliability.
- Improve performance for multiple simultaneous users.

## Developed By

Ragipogula Nageswari
