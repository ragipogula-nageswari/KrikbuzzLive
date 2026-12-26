# Krikbuzz Live – Project Architecture

## 1. Project Overview

Krikbuzz Live is a web-based cricket application developed using Java, MySQL, HTML, CSS and JavaScript.

The main purpose of this project is to display live cricket match updates and provide features such as match predictions, a leaderboard, fan chat and AI-based match assistance.

## 2. Technologies Used

- **Frontend:** HTML, CSS and JavaScript
- **Backend:** Java Servlets
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **Real-Time Communication:** WebSocket
- **AI Integration:** Google Gemini API
- **Server:** Apache Tomcat 9
- **Build Tool:** Maven

## 3. How the Application Works

The application is divided into different parts:

### Frontend

The frontend contains the web pages that users interact with. It displays match scores, ball updates, predictions, leaderboard details and chat messages.

### Backend

Java Servlets handle requests coming from the frontend. They process user login, registration, predictions, chat messages and match-related information.

### Database

MySQL stores user details, match information, ball-by-ball records, predictions and chat messages.

JDBC is used to connect Java code with the MySQL database.

### Match Simulator

A Java-based simulator generates cricket ball events automatically. It updates the match score and saves each ball in the database.

### WebSocket

WebSocket is used to send live match updates to connected users. This allows the scoreboard and ball-by-ball feed to update without refreshing the page.

### AI Integration

Google Gemini AI is used to generate match commentary, answer questions about the current match and assist with chat moderation.

## 4. Main Modules

1. **User Management:** Handles registration, login and logout.
2. **Live Match:** Displays current scores and ball-by-ball updates.
3. **Match Simulation:** Generates automatic cricket match events.
4. **Prediction:** Allows users to predict the winning team.
5. **Leaderboard:** Displays user rankings based on prediction points.
6. **Fan Chat:** Allows users to send and receive messages.
7. **AI Assistance:** Provides match commentary, question answering and chat moderation.

## 5. Database Design

The project uses the following main tables:

| Table Name | Purpose |
|---|---|
| users | Stores registered user details |
| matches | Stores match information and scores |
| balls | Stores ball-by-ball match details |
| predictions | Stores user predictions and points |
| chat | Stores fan chat messages |

The tables are connected using primary keys and foreign keys wherever required.

## 6. Important Design Decisions

- Used Java Servlets to handle backend requests.
- Used JDBC for database operations.
- Used MySQL to store application data permanently.
- Used WebSockets for real-time match updates.
- Used BCrypt to securely store user passwords.
- Used a Java simulator because the project does not depend on physical cricket data feeds.
- Used Gemini AI for additional match-related features.

## 7. Future Improvements

In the future, the application can be improved by adding real cricket data feeds, more match formats, detailed player statistics and better AI response handling.

The project can also be deployed online so that users can access it from anywhere.

## Developed By

**Ragipogula Nageswari**
