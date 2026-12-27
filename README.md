# Krikbuzz Live 🏏

A full-stack live cricket platform built with **Spring Boot, React, and MySQL**. Follow cricket matches, view live scores, explore ball-by-ball updates, make predictions, and interact with AI-powered features.

## 🚀 Features

- **Live Matches** – View ongoing and upcoming cricket matches.
- **Match Centre** – Follow live scores, overs, wickets, and ball-by-ball updates.
- **Real-Time Updates** – WebSocket-based live match updates.
- **Predictions** – Submit match predictions and track your results.
- **Leaderboard** – Compare prediction performance.
- **AI Cricket Assistant** – Ask cricket-related questions.
- **AI Match Insights** – Generate innings highlights from match data.
- **Live Commentary** – Display cricket commentary.
- **Authentication** – User registration and login with JWT-based security.

## 🛠️ Tech Stack

### Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- WebSocket
- REST APIs
- Gemini API
- Maven

### Frontend
- React.js
- JavaScript
- Vite
- Axios
- React Router
- CSS
- Lucide React

### Deployment & Tools
- Docker
- Railway – Backend hosting
- Vercel – Frontend hosting
- Git & GitHub

## 🏗️ Architecture

```text
                 React Frontend
                  (Vercel)
                      |
              REST API / WebSocket
                      |
               Spring Boot Backend
                  (Railway)
                      |
          +-----------+-----------+
          |           |           |
        MySQL      Gemini API   WebSocket
       Database      AI        Updates
```

## 📂 Project Structure

```text
krikbuzz-live/
│
├── krikbuzz-backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/krikbuzz/
│   │       └── resources/
│   ├── pom.xml
│   └── Dockerfile
│
└── krikbuzz-frontend/
    ├── src/
    │   ├── components/
    │   ├── pages/
    │   ├── services/
    │   └── assets/
    ├── package.json
    └── vite.config.js
```

## ⚙️ Local Setup

### Prerequisites

- Java 21+
- Node.js and npm
- MySQL
- Maven

### 1. Clone the Repository

```bash
git clone https://github.com/singhscala/krikbuzz-live.git
cd krikbuzz-live
```

### 2. Backend Setup

```bash
cd krikbuzz-backend
```

Configure your database and API credentials using environment variables or your local configuration.

Start the backend:

```bash
./mvnw spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open another terminal:

```bash
cd krikbuzz-frontend
npm install
npm run dev
```

Frontend runs at:

```text
http://localhost:5173
```

## 🔌 Important API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Backend health check |
| GET | `/api/matches` | Retrieve matches |
| GET | `/api/matches/{matchId}/innings-history` | Retrieve innings history |
| GET | `/api/matches/{matchId}/cycles/{cycleNumber}/innings/{inningsNumber}/summary` | Retrieve innings AI summary |

*Additional endpoints support authentication, predictions, leaderboard, match updates, and AI interactions.*

## 🌐 Live Deployment

- **Frontend:** https://krikbuzz-live-p503m6h72-prachi-si-ngh.vercel.app
- **Backend:** https://krikbuzz-live-production-47396f6c.up.railway.app
- **Health Check:** https://krikbuzz-live-production-47396f6c.up.railway.app/api/health

## 🔐 Environment Variables

Keep credentials outside source control. Configure the required values in your local environment or deployment platform.

Typical configuration:

```properties
SPRING_DATASOURCE_URL=
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=
GEMINI_API_KEY=
```

Frontend environment:

```properties
VITE_API_BASE_URL=
VITE_WS_URL=
```

Never commit API keys, database passwords, or `.env` files.

## 👨‍💻 Author

**Prachi Singh**

- GitHub: https://github.com/singhscala
- LinkedIn: https://www.linkedin.com/in/prachi-dev/

---

*Krikbuzz Live – Bringing cricket closer to fans through real-time updates and intelligent insights.*
