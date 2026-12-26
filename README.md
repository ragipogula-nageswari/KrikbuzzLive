# 🏏 Krikbuzz Live

### Real-Time Cricket Match Centre with AI

Krikbuzz Live is a cricket web application developed to make following live cricket matches more interesting. It displays live scores, ball-by-ball updates and match commentary. Users can also predict match outcomes, check the leaderboard and chat with other cricket fans.

The application also includes AI-powered features for match-related commentary, answering questions and assisting with chat moderation.

## Live Demo

**Live Application:** https://krikbuzzlive-production-530be664.up.railway.app/

**GitHub Repository:** https://github.com/ragipogula-nageswari/KrikbuzzLive

## Features

- **Live Scoreboard:** Displays the current match score, wickets and innings details.
- **Ball-by-Ball Updates:** Shows runs, wickets and commentary for each delivery.
- **Automatic Match Simulation:** Generates cricket ball events automatically.
- **Match Predictions:** Registered users can predict the winning team.
- **Leaderboard:** Displays users based on prediction points.
- **Fan Chat:** Allows users to send messages and interact with other cricket fans.
- **Automatic Chat Updates:** Refreshes chat history automatically without manual page refresh.
- **AI Commentary:** Uses Google Gemini for match-related commentary.
- **Ask the Match:** Allows users to ask questions about the ongoing match.
- **Database-Based AI Fallback:** Provides basic live-score answers from database information when Gemini API quota is unavailable.
- **Chat Moderation:** Includes AI-assisted chat moderation.
- **User Login and Registration:** Allows users to create accounts, log in and log out.
- **Live Match Updates:** Uses WebSockets to send match updates to connected users.

## Technologies Used

### Backend
- Java
- Java Servlets
- JDBC
- MySQL
- WebSocket

### Frontend
- HTML
- CSS
- JavaScript

### Tools and Libraries
- Apache Tomcat 9
- Maven
- Gson
- BCrypt
- Google Gemini API
- Eclipse IDE
- Git and GitHub
- Railway

## How the Project Works

The frontend displays match details and communicates with Java Servlets. The servlets handle user requests and connect to the MySQL database using JDBC.

A Java-based simulator generates ball-by-ball updates and stores delivery information in the database. WebSockets send match updates to connected clients.

The prediction and leaderboard sections use saved user data to calculate and display points. Fan chat retrieves messages automatically using periodic polling. Gemini AI is integrated for match-related commentary, answering questions and assisting with chat moderation.

When the Gemini API quota is unavailable, Ask the Match can provide basic score information directly from the database.

## AI Usage

Google Gemini API is integrated into Krikbuzz Live for:

- Generating AI-based cricket commentary for important match events.
- Answering user questions about the ongoing match.
- Assisting with fan chat message moderation.

The application retrieves live match scores from its MySQL database. AI responses are restricted to the match information provided to the AI service.

A database-based fallback is implemented for basic score questions when the Gemini API is temporarily unavailable due to quota limits.

## How to Run the Project

### Requirements
- JDK 17 or later (use the version configured in the project)
- Apache Tomcat 9
- MySQL 8
- Maven
- Eclipse IDE

### 1. Clone the Project

```bash
git clone https://github.com/ragipogula-nageswari/KrikbuzzLive.git
```

### 2. Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE krikbuzz_live;
```

Create the required database tables before running the application. Refer to `ARCHITECTURE.md` for the database design.

### 3. Configure Environment Variables

The repository contains an `.env.example` file.

Configure these environment variables in your runtime:

```env
DB_URL=jdbc:mysql://localhost:3306/krikbuzz_live
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
GEMINI_API_KEY=your_gemini_api_key
```

Replace the example values with your own credentials. Never upload real passwords or API keys to GitHub.

### 4. Run the Project

1. Import the project into Eclipse as an existing Maven project.
2. Configure Apache Tomcat 9.
3. Set the required environment variables in the runtime.
4. Build the project using Maven.
5. Run the application on Tomcat.

### 5. Open the Application

```text
http://localhost:8081/KrikbuzzLive/
```

### WebSocket URL

**Local:**

```text
ws://localhost:8081/KrikbuzzLive/ws
```

**Production:**

```text
wss://krikbuzzlive-production-530be664.up.railway.app/ws
```

The WebSocket connection supports match-specific updates using the match ID and last received sequence number.

## Test Login Instructions

The application supports user registration and login.

1. Open the live application.
2. Select Register and create a new account.
3. Log in using your registered email and password.
4. Test the prediction and fan chat sections.
5. Log out to test protected-page access.

## Feature Status

| Feature | Testing Status |
|---|---|
| Live application | Tested |
| Live scoreboard | Tested |
| Ball-by-ball updates | Tested |
| Automatic match simulation | Tested |
| WebSocket connection | Tested |
| Fan chat | Tested |
| Automatic chat updates | Tested |
| Predictions | Tested |
| Leaderboard | Tested |
| Ask the Match database fallback | Tested |
| Gemini AI response availability | Subject to API quota |

## Future Improvements

- Improve WebSocket scalability.
- Add notifications for important match events.
- Improve AI-generated innings summaries.
- Enhance the mobile experience.
- Improve AI service availability and quota handling.

---

**Deployment update:** December 26, 2026.
