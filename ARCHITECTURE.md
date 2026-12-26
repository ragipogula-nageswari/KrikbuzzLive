# 🏏 Krikbuzz Live – Project Architecture

## 1. Project Overview

Krikbuzz Live is a web-based cricket application developed using Java, MySQL, HTML, CSS and JavaScript.

The application provides live cricket scores, ball-by-ball updates, match predictions, a leaderboard, fan chat and AI-powered match assistance.

It uses a Java-based match simulator to generate cricket events, MySQL to store match information and WebSockets to distribute live match updates.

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
    B <-->|WebSocket| D[WebSocket Hub]
    C --> E[JDBC]
    E --> F[(MySQL Database)]
    G[Java Match Simulator] --> F
    G --> D
    C <--> H[Google Gemini API]
    C --> F
```

### Frontend

The frontend provides the user interface for:

- Live match scores.
- Ball-by-ball updates.
- User registration and login.
- Match predictions.
- Leaderboard.
- Fan chat.
- Ask the Match AI.

It communicates with the backend through HTTP requests and receives live match updates through WebSockets.

### Backend

Java Servlets handle application requests, including user management, match information, predictions, leaderboard data, chat messages and AI-related requests.

### Database

MySQL stores user details, match information, ball records, predictions and chat messages. JDBC connects the Java backend with the database.

### Match Simulator

A Java-based simulator generates cricket ball events, updates match scores and wickets, and saves ball-by-ball records in MySQL.

The simulator runs periodically using a scheduled executor.

### WebSocket

WebSocket provides real-time communication between the server and connected browsers.

It distributes match updates such as ball events, score changes and commentary. Match-specific connections use a match ID and sequence number to support reconnecting clients and retrieving missed ball updates.

WebSocket messages are queued per client to avoid overlapping asynchronous writes.

### Fan Chat

Fan Chat uses periodic HTTP polling to retrieve new messages automatically without requiring a manual page refresh.

Chat messages are stored in the database and AI-assisted moderation is integrated.

### AI Integration

Google Gemini API is used for:

- Match-related question answering.
- AI-generated cricket commentary.
- AI-assisted chat moderation.

When Gemini is unavailable due to API quota limits, Ask the Match provides basic score information directly from the database.

## 4. Main Application Modules

1. **User Management:** Registration, login and logout.
2. **Live Match:** Displays current scores and ball-by-ball updates.
3. **Match Simulator:** Generates automatic cricket match events.
4. **Prediction:** Allows registered users to predict the match winner.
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
| match_id | INT | Related match ID |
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
| user_id | INT | Related user ID |
| match_id | INT | Related match ID |
| predicted_winner | VARCHAR(100) | Predicted winning team |
| points | INT | Points earned |

The prediction system stores the user's predicted winning team. Points are awarded when the prediction matches the actual match winner.

### 5.5 Chat Messages

| Column | Data Type | Description |
|---|---|---|
| id | INT | Primary key |
| user_id | INT | User who sent the message |
| match_id | INT | Related match ID |
| message | TEXT | Chat message |
| created_at | TIMESTAMP | Message creation time |

**Note:** Confirm the column names, data types, constraints and relationships against the actual MySQL tables. This document describes the current logical database design; it is not a substitute for the actual SQL schema.

## 6. API and Communication Design

The application uses HTTP endpoints for backend operations and WebSockets for live match communication.

### Implemented and tested API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Checks application health |
| GET | `/api/matches` | Retrieves match information |
| GET | `/api/matches/{id}/balls?since={seq}` | Retrieves ball records after a sequence number |

### WebSocket

**Endpoint:**

```text
/ws?matchId={id}&since={seq}
```

The WebSocket connection is used to receive live match updates. The sequence number supports recovery of missed ball events when reconnecting.

### Other application operations

The application also provides servlet-based operations for user authentication, predictions, leaderboard, fan chat and Ask the Match.

These application operations should not be confused with the complete REST API contract. Additional contest-required API routes should be implemented and tested separately if required.

## 7. Data Flow

1. Users open the application in a browser.
2. The frontend sends requests to Java Servlets.
3. Servlets communicate with MySQL using JDBC.
4. The match simulator generates ball events and saves them in the database.
5. The simulator distributes live match updates through WebSockets.
6. Connected clients receive match updates.
7. Reconnecting clients can request missed ball records using the last received sequence number.
8. Fan Chat retrieves new messages using periodic polling.
9. Predictions and leaderboard use stored user and match data.
10. Google Gemini provides AI-powered match assistance when available.

## 8. Technical Decisions and Trade-offs

- **Java Servlets:** Handle backend requests and application logic.
- **MySQL:** Stores users, matches, balls, predictions and chat messages.
- **JDBC:** Connects Java with the database.
- **WebSocket:** Provides real-time match updates without repeated page refreshes.
- **Sequence-based recovery:** Helps reconnecting clients retrieve missed ball events.
- **Chat Polling:** Automatically retrieves messages but creates repeated HTTP requests.
- **Google Gemini:** Provides AI-powered commentary, question answering and chat moderation. API quota limits may temporarily affect availability.
- **Database fallback:** Provides basic score answers when Gemini is unavailable.
- **Railway:** Hosts the application online.

## 9. AI Usage

Google Gemini API is integrated for match-related commentary, answering questions using available match information and assisting with chat moderation.

AI tools were also used during development for debugging, understanding errors and improving the application. Generated code was reviewed and tested during development.

Live match scores are retrieved from the application's database. When Gemini is unavailable due to API quota limits, basic score questions can be answered using database information.

## 10. Future Improvements

- Implement all remaining contest-required REST API endpoints.
- Improve authentication and role-based authorization.
- Improve WebSocket scalability.
- Add notifications for important match events.
- Improve AI-generated innings summaries.
- Enhance mobile responsiveness.
- Improve error handling and monitoring.
- Add more detailed match statistics and prediction options.
