# 🏏 Krikbuzz Live

### Real-Time Cricket Match Centre with AI

Krikbuzz Live is a cricket web application that I developed to make following a live cricket match more interesting. It displays live scores, ball-by-ball updates and match commentary. Users can also predict the winning team, check the leaderboard and chat with other cricket fans.

I have also added some AI features to provide match commentary and answer questions related to the ongoing match.

## Live Demo

**Live Application:** https://krikbuzzlive-production-530be664.up.railway.app/

**GitHub Repository:** https://github.com/ragipogula-nageswari/KrikbuzzLive

## Features

- **Live Scoreboard:** Shows the current match score, wickets and innings details.
- **Ball-by-Ball Updates:** Displays the runs, wickets and commentary for each ball.
- **Automatic Match Simulation:** Generates cricket balls automatically so the demo match keeps running.
- **Match Predictions:** Registered users can predict which team will win.
- **Leaderboard:** Displays users based on the points they earn from correct predictions.
- **Fan Chat:** Users can send messages and interact with other cricket fans.
- **AI Commentary:** Uses Google Gemini to generate commentary for important match events.
- **Ask the Match:** Users can ask questions about the current match.
- **Chat Moderation:** Checks chat messages and helps prevent inappropriate content.
- **User Login and Registration:** Allows users to create an account, log in and log out securely.
- **Live Updates:** Uses WebSockets to send match updates to connected users without refreshing the page.

## Technologies Used

**Backend**
- Java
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
- Google Gemini AI
- Eclipse IDE
- Git and GitHub
- Railway

## How the Project Works

The frontend displays the match details and communicates with the Java Servlets. The servlets handle user requests and connect to the MySQL database using JDBC.

A Java-based simulator generates ball-by-ball updates and saves the details in the database. WebSockets are used to send these updates to users in real time.

The prediction and leaderboard sections use the saved user data to calculate and display points. Gemini AI is used for match commentary, answering questions and assisting with chat moderation.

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

Open MySQL and create the database:

```sql
CREATE DATABASE krikbuzz_live;
```

Create the required database tables before running the application.

### 3. Set the environment variables

Configure the following environment variables on your computer:

```text
DB_URL=jdbc:mysql://localhost:3306/krikbuzz_live
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
GEMINI_API_KEY=your_gemini_api_key
```

Use your own database credentials and Gemini API key. Do not upload actual passwords or API keys to GitHub.

### 4. Run the project

- Import the project into Eclipse as an existing Maven project.
- Configure Apache Tomcat 9.
- Set the required environment variables.
- Build the project using Maven.
- Run the application on the Tomcat server.

### 5. Open the application

```text
http://localhost:8081/KrikbuzzLive/
```

### WebSocket URL

```text
ws://localhost:8081/KrikbuzzLive/live
```

## AI Integration

I used Google Gemini AI to add the following features:

- Generating commentary for match events.
- Answering questions about the current match.
- Assisting with chat moderation.

These features require a valid Gemini API key and available API quota.

## Deployment

The application is deployed using Railway and can be accessed online.

**Live URL:** https://krikbuzzlive-production-530be664.up.railway.app/

## Future Improvements

There are still some things I would like to improve in this project:

- Make AI responses more reliable.
- Add more cricket formats and match details.
- Improve the application for multiple users.
- Include more player statistics.
- Improve real-time chat
