# 🏏 Krikbuzz Live

### Real-Time Cricket Match Centre with AI

Krikbuzz Live is a cricket web application that I developed to make following a live cricket match more interesting. It displays live scores, ball-by-ball updates and match commentary. Users can also predict the winning team, check the leaderboard and chat with other cricket fans.

I have also added AI features to provide match-related commentary and answer questions about the ongoing match.

## Live Demo

**Live Application:** https://krikbuzzlive-production-530be664.up.railway.app/

**GitHub Repository:** https://github.com/ragipogula-nageswari/KrikbuzzLive

## Features

- **Live Scoreboard:** Shows the current match score, wickets and innings details.
- **Ball-by-Ball Updates:** Displays runs, wickets and commentary for each ball.
- **Automatic Match Simulation:** Generates cricket ball events automatically.
- **Match Predictions:** Registered users can predict which team will win.
- **Leaderboard:** Displays users based on prediction points.
- **Fan Chat:** Allows users to send messages and interact with other cricket fans.
- **AI Commentary:** Uses Google Gemini for match-related commentary.
- **Ask the Match:** Allows users to ask questions about the current match.
- **Chat Moderation:** Includes AI-assisted chat moderation.
- **User Login and Registration:** Allows users to create an account, log in and log out securely.
- **Live Updates:** Uses WebSockets to send match updates to connected users without refreshing the page.

## Technologies Used

**Backend**
- Java 17
- Java Servlets
- JDBC
- MySQL
- WebSocket

**Frontend**
- HTML
- CSS
- JavaScript

**Tools and Libraries**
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

A Java-based simulator generates ball-by-ball updates and saves the details in the database. WebSockets send match updates to connected users.

The prediction and leaderboard sections use saved user data to calculate and display points. Gemini AI is integrated for match-related commentary, answering questions and assisting with chat moderation.

## How to Run the Project

### Requirements

- JDK 17 or later
- Apache Tomcat 9
- MySQL 8
- Maven
- Eclipse IDE

### 1. Clone the project

```bash
git clone https://github.com/ragipogula-nageswari/KrikbuzzLive.git
```

### 2. Create the database

Open MySQL and execute:

```sql
CREATE DATABASE krikbuzz_live;
```

Create the required database tables before running the application. Refer to the project database design in `ARCHITECTURE.md`.

### 3. Configure environment variables

The repository contains an `.env.example` file.

Configure these environment variables in your local runtime:

```env
DB_URL=jdbc:mysql://localhost:3306/krikbuzz_live
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
GEMINI_API_KEY=your_gemini_api_key
```

Replace the example values with your own credentials. Never upload real passwords or API keys to GitHub.

### 4. Run the project

- Import the project into Eclipse as an existing Maven project.
- Configure Apache Tomcat 9.
- Set the required environment variables.
- Build the project using Maven.
- Run the application on Tomcat.

### 5. Open the application

```text
http://localhost:8081/KrikbuzzLive/
```

### WebSocket URL

```text
ws://localhost:8081/KrikbuzzLive/live
```

## Test Login Instructions

The application supports user registration and login.

1. Open the live application.
2. Select Register and create a new account using your own details.
3. Log in using the registered email and password.
4. Open the prediction and chat sections after logging in.
5. Log out to test the protected-page access.

A separate public demo username and password are not provided. Do not share your personal account password.

## Feature Status

The following features have been tested during deployment:

| Feature | Testing Status |
|---|---|
| Live application access | Tested |
| Live scoreboard
