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
```

### Frontend

The frontend provides the user interface for live scores, ball updates, registration, login, predictions, leaderboard, fan chat and AI assistance.

### Backend

Java Servlets handle registration, authentication, match information, predictions, leaderboard data, chat messages and AI-related requests.

### Database

MySQL stores user details, match information, ball records, predictions and chat messages. JDBC connects the Java backend with the MySQL database.

### Match Simulator

A Java-based simulator generates cricket ball events, updates match scores and wickets, and saves ball-by-ball records in MySQL.

### WebSocket

WebSocket provides real-time communication between the server and connected browsers. It distributes live match updates without requiring users to refresh the page.

### Fan Chat

Fan Chat uses periodic HTTP polling to retrieve new messages automatically without requiring a manual page refresh.

### AI Integration

Google Gemini API is used for match-related question answering, AI-generated commentary and AI-assisted chat moderation.

## 4. Main Application Modules

1. **User Management:** Registration, login and logout.
2. **Live Match:** Displays current scores and ball-by-ball updates.
3. **Match Simulator:** Generates automatic cricket match events.
4. **Prediction:** Allows users to predict match outcomes.
5. **Leaderboard:** Displays rankings based on prediction points.
6. **Fan Chat:** Allows users to send and receive messages.
7. **AI Assistance:** Provides match-related answers and AI-powered features.

## 5. Database Design

The application uses five main MySQL tables.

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
| id | INT | Primary key and delivery sequence |
| match_id | INT | Match ID |
| innings | INT | Innings number |
| over_number | INT | Over number |
| ball_number | INT | Ball number |
| runs | INT | Runs scored |
| is_wicket | TINYINT(1) | Wicket indicator |
| commentary | TEXT | Ball commentary |
| created_at | TIMESTAMP | Record creation time |

### 5.4 Predictions

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| user_id | INT | User ID |
| match_id | INT | Match ID |
| predicted_winner | VARCHAR(100) | Predicted winning team |
| points | INT | Points earned |

### 5.5 Chat Messages

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| user_id | INT | User who sent the message |
| match_id | INT | Related match ID |
| message | TEXT | Chat message |
| created_at | TIMESTAMP | Message creation time |

*Note: Confirm these columns and data types against your actual MySQL tables.*

## 6. Data Flow

1. Users open the application in a browser.
2. The frontend sends requests to Java Servlets.
3. Servlets communicate with MySQL using JDBC.
4. The match simulator generates ball events and saves them in the database.
5. WebSockets distribute live match updates.
6. Fan Chat retrieves new messages using periodic polling.
7. Predictions and leaderboard use stored user and match data.
8. Google Gemini provides AI-powered match assistance.

## 7. Technical Decisions and Trade-offs

- **Java Servlets:** Handle backend requests and application logic.
- **MySQL:** Stores users, matches, balls, predictions and chat messages.
- **JDBC:** Connects Java with the database.
- **WebSocket:** Provides real-time match updates.
- **Chat Polling:** Automatically retrieves messages but creates repeated HTTP requests.
- **Google Gemini:** Provides AI-powered commentary and match answers. API limits may temporarily affect availability.
- **Railway:** Hosts the application online.

## 8. AI Usage

Google Gemini API is used for match-related commentary, answering questions using available match information and assisting with chat moderation.

AI tools were also used during development for debugging, understanding errors and improving the application. Generated code was reviewed and tested during development.

## 9. Future Improvements

- Improve WebSocket scalability.
- Add notifications for important match events.
- Improve AI-generated innings summaries.
- Enhance mobile responsiveness.
- Improve error handling and monitoring.
