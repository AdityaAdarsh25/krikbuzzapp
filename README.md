# 🏏 Krikbuzz

A real-time live cricket match simulator, commentary platform, and fan engagement app. Powered by **Spring Boot** and **WebSockets**, Krikbuzz streams ball-by-ball updates every 3 seconds with strict **role-based access control (RBAC)**, a two-stage commentary engine (instant template + async LLM), a match-aware AI Q&A bot, live fan chat, and an over-by-over prediction leaderboard.

---

## ✨ Key Features

- **Real-Time Ball-by-Ball Streaming:** Custom WebSocket engine (`BallWebSocketHandler`) pushes live match events every 3 seconds, complete with sequence replay buffering for reliable client sync.
- **Role-Based Access Control (RBAC):** Secured with **Spring Security & JWT** so each user role (e.g., viewer, admin/scorer) only accesses the endpoints and controls they are intended to.
- **Two-Stage Commentary Engine:** Delivers zero-latency updates by rendering randomized `TemplateCommentary` immediately on every ball, then asynchronously loading richer **LLM-generated commentary** seconds later.
- **Match-Aware AI Q&A Bot:** Built with a dedicated `ASK` service and `MatchFactsService` so viewers can ask natural-language questions about the live match (e.g., *"Who is the highest scorer?"*) and get grounded, real-time answers.
- **Live Fan Chat:** Interactive real-time chatroom allowing viewers to communicate and react together during matches.
- **Over-Prediction System & Leaderboard:** Viewers can predict how many runs will be scored in the upcoming over and climb a live leaderboard based on accuracy.

---

## 🛠️ Tech Stack

### Backend
- **Language:** Java
- **Framework:** Spring Boot
- **Security:** Spring Security + JWT (Role-Based Access Control)
- **Database & ORM:** Spring Data JPA, PostgreSQL
- **Real-Time:** WebSockets (`BallWebSocketHandler`)
- **AI / Commentary:** Two-stage pipeline (`TemplateCommentary` + LLM integration), `MatchFactsService`, `ASK` service
- **Deployment:** Docker & Render

### Frontend
- Deployed live on GitHub Pages, communicating with the Render backend via HTTPS REST APIs and `wss://` WebSockets.

---

## 🏗️ Architecture Highlights

```text
Live Match Engine (3s interval)
        │
        ├──► TemplateCommentary (instant ball update) ──► WebSocket Broadcast ──► Viewers
        │                                                       │
        ├──► LLM Commentary (async enhancement) ────────────────┘
        │
        ├──► MatchFactsService ◄──► ASK AI Bot (live viewer Q&A)
        │
        └──► Over Prediction Engine ──► Live Leaderboard
🚀 Getting Started (Local Setup)
Prerequisites
Java 21+

Maven

Docker (optional, for containerized runs)

LLM API Key (configured via environment variables)

1. Clone the repository
Bash
git clone [https://github.com/](https://github.com/)<your-username>/<your-repo-name>.git
cd https://github.com/AdityaAdarsh25/krikbuzzapp
2. Configure Environment Variables
Set the required environment variables in your shell, IDE (IntelliJ IDEA), or a .env file:

Database connection URL & credentials

JWT signing secret

LLM API key

3. Run the Backend
Using Maven:

Bash
mvn spring-boot:run
Or using Docker:

Bash
docker build -t krikbuzz-backend .
docker run -p 8080:8080 --env-file .env krikbuzz-backend

credentials:
ADMIN_EMAIL=avishaysingh@gmail.com
ADMIN_PASSWORD=test@123

🌐 Live Deployment
https://krikbuzzapp-xp27.onrender.com

Note: On Render's free tier, the backend may spin down after 15 minutes of inactivity. The first request after sleep can take 30–50 seconds to wake up.

