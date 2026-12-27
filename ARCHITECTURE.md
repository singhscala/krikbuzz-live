# Krikbuzz Live — Project Architecture & Working Guide

## 1. Project overview

**Krikbuzz Live** is a real-time cricket match centre. Fans can follow a live scorecard, receive ball-by-ball updates, make over predictions, chat with other fans, read AI-generated commentary, and ask questions about the match.

The application uses a React frontend and a Spring Boot backend. MySQL stores the permanent match data, Redis supports real-time messaging and rate limiting, WebSocket pushes live deliveries to connected clients, and Gemini provides AI features.

### Technology stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React + Vite | Match centre UI and user interactions |
| Backend | Java 21 + Spring Boot | REST APIs and application logic |
| Persistence | Spring Data JPA + Hibernate | Java entities mapped to database tables |
| Database | MySQL | Permanent storage |
| Authentication | Spring Security + JWT | Signup, login and protected APIs |
| Live updates | WebSocket | Push new deliveries to connected fans |
| Messaging / rate limit | Redis Pub/Sub + Redis | Cross-instance event distribution and chat limits |
| AI | Gemini | Commentary, grounded match Q&A and moderation |
| Testing | JUnit 5 + Mockito | Unit and integration tests |
| Build | Maven | Dependency and build management |
| Deployment | Docker / Docker Compose | Run application services consistently |

---

## 2. High-level architecture

```text
                       FANS / ADMIN
                            |
                            v
                    React + Vite UI
                     |           |
                 REST API     WebSocket
                     |           |
                     v           v
              Spring Boot Backend
              |       |        |
              |       |        +---- WebSocket Handler
              |       |
              |       +------------- Spring Security + JWT
              |
       ------------------------------------------------
       |          |           |          |            |
    Match      Ball       Prediction    Chat         AI
    Service   Service     Service      Service     Service
       |          |           |          |            |
       ------------------------------------------------
                            |
                  Repositories (JPA)
                            |
                  MySQL Database
                            |
                         Redis
                  Pub/Sub + Rate Limit

                  Gemini AI Service
```

### Request flow

1. The frontend sends an HTTP request or opens a WebSocket connection.
2. Spring Security checks the JWT for protected operations.
3. The controller receives the request and validates its request DTO.
4. The service applies business rules and coordinates the operation.
5. The repository reads or writes data using JPA.
6. MySQL stores the durable data.
7. For live deliveries, the backend publishes an event to WebSocket clients (and Redis when cross-instance distribution is enabled).
8. The React UI updates the score without requiring a page refresh.

---

## 3. Backend package responsibilities

The backend root package is `com.krikbuzz`.

| Package | Responsibility |
|---|---|
| `config` | Application startup configuration, demo data and infrastructure configuration |
| `controller` | REST endpoints; receives requests and returns responses |
| `service` | Service interfaces defining application operations |
| `service.impl` | Implementations of service interfaces and business logic |
| `repository` | Spring Data JPA database access |
| `dto` | Request and response objects exchanged through APIs |
| `auth` | Signup, login and token-generation logic |
| `security` | JWT filter, user-details service and Spring Security configuration |
| `entity.user` | User entity and role |
| `entity.match` | Match entity and match status |
| `entity.innings` | Innings entity and innings status |
| `entity.ball` | Ball entity, extras and wicket types |
| `entity.prediction` | Prediction entity and prediction bucket |
| `entity.chat` | Chat message entity |
| `entity.ai` | AI-related entities and currently the match sequence entity |

### Controller

Controllers are the API entry points. They should:
- Map HTTP routes to Java methods.
- Read path variables, query parameters and request bodies.
- Apply `@Valid` to validated request DTOs.
- Call the appropriate service.
- Return response DTOs and suitable HTTP status codes.

Controllers should not contain database queries or complex business rules.

### Service interface and implementation

The service interface declares what an operation can do. The implementation performs the actual business logic.

Example:

```java
public interface BallService {
    BallResponse addBall(String matchId, BallRequest request);
}
```

`BallServiceImpl` implements this operation. This separation makes the code easier to test and maintain.

### Repository

Repositories extend `JpaRepository` and provide database operations. Spring Data JPA generates many queries from method names. Custom JPQL queries can be used when needed, such as locking a match sequence row.

### Entity

Entities represent persistent database records. Hibernate maps entity fields and relationships to MySQL tables. Entities are not returned directly from controllers.

### DTO

DTOs define the API contract:
- **Request DTO:** data accepted from the client, with validation annotations where appropriate.
- **Response DTO:** data intentionally returned to the client.

Do not accept backend-controlled values such as database IDs, sequence numbers, match status or calculated totals from ordinary client requests.

---

## 4. Main domain components

### User and authentication

**User entity**
- Stores the user's ID, name, email, hashed password, role and creation time.
- Email is unique.
- Roles are `FAN` and `ADMIN`.

**Signup**
1. Frontend submits name, email and password.
2. Request DTO validates the input.
3. Backend checks whether the email already exists.
4. Password is hashed with BCrypt.
5. New public signups receive the `FAN` role.
6. Backend returns a JWT and safe user details.

**Login**
1. User submits email and password.
2. Spring Security authenticates the credentials.
3. Backend generates a signed JWT.
4. Frontend sends the token as `Authorization: Bearer <token>` on protected requests.

The public signup request must not let a user choose `ADMIN`. Admin accounts should be provisioned through a controlled process.

### Match

**Match entity**
- Identified by a string ID; the demo match uses the exact ID `demo`.
- Stores match name, two teams, status, current innings and creation time.
- Match statuses: `UPCOMING`, `LIVE`, `COMPLETED`.

**MatchRequest**
- Accepts match name and team names.
- Uses validation annotations.
- Does not accept the match ID, status or current innings from the client.

**MatchResponse**
- Returns match ID, name, teams, status and current innings.

**MatchService**
- Retrieves matches.
- Creates a match from a validated request.
- Maps entities to response DTOs.

**MatchController**
- `GET /api/matches` lists matches.
- `POST /api/matches` creates a match (should be restricted to admins).

### Innings

An innings belongs to a match and stores:
- Innings number.
- Batting and bowling teams.
- Total runs.
- Wickets.
- Number of legal balls.
- Status: `NOT_STARTED`, `IN_PROGRESS` or `COMPLETED`.

The demo initializer creates the demo match and its first innings if they do not already exist. The demo's first innings starts with India batting against Australia, with a score of 0/0.

### Ball / delivery

A `Ball` is one recorded delivery. It belongs to an innings and stores:
- Match-wide sequence number.
- Over and ball position.
- Batter and bowler.
- Batter runs, extra runs and total runs.
- Extra type.
- Whether the delivery is legal.
- Whether a wicket fell and its type.
- Creation time.

Extra types:
- `NONE`
- `WIDE`
- `NO_BALL`
- `BYE`
- `LEG_BYE`

Wicket types include bowled, caught, LBW, run out, stumped and other supported dismissals.

**BallRequest**
- Accepts batter, bowler, batter runs, extra runs, extra type and wicket details.
- Does not accept sequence, over number, ball number, total runs or legal-ball status.

**BallResponse**
- Returns the recorded delivery details, including backend-calculated values.

**BallService**
- Finds the active innings.
- Allocates the next match-wide sequence number.
- Determines whether the delivery counts as a legal ball.
- Calculates total runs.
- Persists the delivery.
- Updates innings runs, wickets and legal-ball count.
- Returns a `BallResponse`.

Cricket scoring rules:
- Wide and no-ball deliveries do not count towards the six legal balls in an over.
- Byes and leg-byes are legal deliveries.
- Total runs for the delivery are batter runs plus extras.
- Overs are derived from legal balls: completed overs and remaining legal balls.
- Run rate is total innings runs divided by overs bowled; handle zero legal balls to avoid division by zero.

**Sequence allocation**
- `MatchSequence` stores the last sequence number for a match.
- The sequence is match-wide, not restarted for a new innings.
- A transaction obtains a pessimistic write lock on the match's sequence row, increments it and saves the ball.
- The sequence update and ball insert must be in the same transaction so they roll back together.
- A unique database constraint on `(match_id, seq)` is an additional integrity safeguard.

**Ball APIs**
- `GET /api/matches/{id}/balls?since={seq}` returns all balls with sequence greater than `since`, ordered ascending.
- This endpoint supports initial scorecard loading and reconnect replay.

### Scoreboard

The scoreboard is derived from persisted innings and delivery data. It should show:
- Batting team.
- Runs and wickets.
- Overs.
- Run rate.
- Recent deliveries / current over.

Do not trust the browser to calculate or submit the official score. The backend is the source of truth.

---

## 5. Live simulator and WebSocket

### Simulator

The simulator generates demo deliveries continuously:
- The demo match ID is `demo`.
- It runs continuously once activated.
- It produces at least one delivery every three seconds.
- Each generated delivery goes through the same ball-recording business logic as any other delivery.
- It must not create multiple competing loops when the simulate endpoint is called repeatedly.

`POST /api/matches/{id}/simulate` is an admin-only operation.

### WebSocket

The WebSocket endpoint is:

```text
/ws?matchId=demo&since=0
```

When a delivery is saved:
1. Backend creates a ball event.
2. Event contains `type: "ball"` and the increasing `seq`, plus delivery data.
3. WebSocket handler broadcasts the event to clients following that match.
4. Connected React clients update their scorecard.

### Reconnection and missed events

A reconnecting client sends its last processed sequence in `since`.

The server must:
1. Establish the live subscription and temporarily buffer new events.
2. Fetch all persisted deliveries with sequence greater than `since`, ordered ascending.
3. Send the missed deliveries in order.
4. Send buffered events not already included in replay.
5. Continue with live events.

This avoids missing a delivery between the replay database query and live subscription. Clients should also ignore duplicate sequence numbers they have already processed.

### Redis Pub/Sub

For a single backend instance, an in-memory WebSocket broadcaster can deliver events to connected clients. Redis Pub/Sub is needed to distribute delivery events between multiple backend instances:
- Instance A saves a delivery and publishes the event to Redis.
- Other instances receive the event.
- Each instance broadcasts it to its own connected WebSocket clients.

MySQL remains the durable source for replay. Redis Pub/Sub is not a replacement for storing balls in MySQL.

---

## 6. Predictions and leaderboard

A fan predicts the run bucket for an innings and over.

Prediction buckets:
- `ZERO_TO_FIVE` (0–5 runs)
- `SIX_TO_TEN` (6–10 runs)
- `ELEVEN_PLUS` (11 or more runs)

**Prediction entity**
- User.
- Innings.
- Over number.
- Selected bucket.
- Awarded points.
- Creation time.

A unique constraint on `(user_id, innings_id, over_number)` prevents multiple predictions by the same fan for the same over.

**Prediction flow**
1. Fan selects a bucket before the over starts.
2. Backend checks that the over has not started.
3. Backend checks that the fan has not already predicted for that over.
4. Prediction is stored.
5. When the over completes, backend determines the actual run bucket and awards points.

Scoring:
- Exact bucket: 10 points.
- Adjacent bucket: 3 points.
- Other bucket: 0 points.

The leaderboard aggregates each fan's points and sorts users by total score.

APIs:
- `POST /api/matches/{id}/predictions`
- `GET /api/matches/{id}/leaderboard`

The backend must enforce the lock time and one-prediction rule; frontend disabling alone is not sufficient.

---

## 7. Fan chat and moderation

**ChatMessage entity**
- Match.
- User.
- Message text.
- Moderation result/status.
- Creation time.

**Chat flow**
1. Authenticated fan submits a message.
2. Backend checks the rate limit: maximum 5 messages in 10 seconds.
3. AI moderation checks the message for abusive content.
4. If rejected, API returns HTTP `422 Unprocessable Entity`.
5. If accepted, message is stored and broadcast to fans in that match.

Redis is used for rate limiting so the limit can be shared across backend instances. Moderation must happen before the message is persisted or broadcast.

API:
- `POST /api/matches/{id}/chat`

---

## 8. AI features

### AI commentary

For each persisted delivery:
1. Ball service stores the delivery and updates the score.
2. An asynchronous task receives the saved delivery and relevant match facts.
3. Gemini generates a concise, one-line commentary based only on those facts.
4. Commentary is stored and made available to clients.

AI generation must not block the delivery's persistence or live score broadcast. If Gemini is unavailable, the match must continue working.

**Commentary entity**
- Associated ball.
- Match.
- Commentary text.
- Creation time.

One commentary record should be associated with each ball at most.

### Ask the match

API:

```text
POST /api/matches/{id}/ask
```

Request contains a question; response contains:

```json
{
  "answer": "..."
}
```

Flow:
1. Receive the question.
2. Fetch relevant facts from stored match, innings and ball data.
3. Give Gemini only those facts and the question.
4. Instruct it to answer from the supplied facts only.
5. If the answer is not supported by stored data, return a clear response that the information is unavailable.

Gemini must not invent scores, player statistics or match events.

---

## 9. API contract checklist

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/health` | Health check; returns `{"status":"ok"}` |
| `POST` | `/api/auth/signup` | Register a fan |
| `POST` | `/api/auth/login` | Authenticate and return JWT |
| `GET` | `/api/matches` | List matches |
| `GET` | `/api/matches/{id}/balls?since={seq}` | Fetch deliveries after a sequence |
| WebSocket | `/ws?matchId={id}&since={seq}` | Replay missed balls and receive live events |
| `POST` | `/api/matches/{id}/predictions` | Submit an over prediction |
| `GET` | `/api/matches/{id}/leaderboard` | Get prediction leaderboard |
| `POST` | `/api/matches/{id}/chat` | Send a moderated chat message |
| `POST` | `/api/matches/{id}/ask` | Ask a grounded match question |
| `POST` | `/api/matches/{id}/simulate` | Start the admin-only simulator |

All protected HTTP operations require a valid Bearer token. The exact public/protected access policy for match reading and WebSocket connections should be applied consistently with the assignment contract.

---

## 10. Frontend components

Suggested React component structure:

```text
src/
├── api/
│   ├── axiosClient.js
│   ├── authApi.js
│   ├── matchApi.js
│   ├── predictionApi.js
│   └── chatApi.js
├── components/
│   ├── Navbar.jsx
│   ├── MatchCard.jsx
│   ├── ScoreHeader.jsx
│   ├── Scoreboard.jsx
│   ├── RecentBalls.jsx
│   ├── PredictionPanel.jsx
│   ├── Leaderboard.jsx
│   ├── ChatPanel.jsx
│   ├── CommentaryPanel.jsx
│   └── AskMatch.jsx
├── pages/
│   ├── Login.jsx
│   ├── Signup.jsx
│   ├── MatchList.jsx
│   └── MatchCentre.jsx
├── hooks/
│   └── useMatchWebSocket.js
├── context/
│   └── AuthContext.jsx
└── App.jsx
```

Responsibilities:
- `axiosClient`: base URL and JWT attachment.
- `AuthContext`: logged-in user and authentication state.
- `MatchList`: fetch and display available matches.
- `MatchCentre`: compose the live match experience.
- `ScoreHeader` / `Scoreboard`: current score and innings information.
- `RecentBalls`: recent delivery sequence.
- `useMatchWebSocket`: connect, receive events, reconnect and avoid duplicate sequence processing.
- `PredictionPanel`: submit and display a fan's prediction.
- `Leaderboard`: show prediction rankings.
- `ChatPanel`: send and receive moderated chat.
- `CommentaryPanel`: show generated commentary.
- `AskMatch`: submit questions and display grounded answers.

The UI should include loading, empty and error states, work on mobile screens, and support keyboard navigation and screen readers.

---

## 11. Database entities and relationships

Conceptual relationships:

```text
User 1 -------- * Prediction
User 1 -------- * ChatMessage

Match 1 ------- * Innings
Match 1 ------- * ChatMessage
Match 1 ------- * Commentary
Match 1 ------- 1 MatchSequence

Innings 1 ----- * Ball
Innings 1 ----- * Prediction

Ball 1 -------- 0..1 Commentary
```

Main tables are expected to include:
- `users`
- `matches`
- `innings`
- `balls`
- `match_sequences`
- `predictions`
- `chat_messages`
- `commentaries`

Hibernate/JPA generates and updates the tables from entity mappings in the current development setup. Entity relationships and unique constraints define data integrity.

---

## 12. Security and reliability rules

1. Store passwords using BCrypt; never store plaintext passwords.
2. Public signup always creates a `FAN`.
3. Restrict match creation and simulation to `ADMIN`.
4. Validate incoming request DTOs using Jakarta Validation and `@Valid`.
5. Centralize error responses in a `GlobalExceptionHandler`.
6. Do not expose entities or password hashes in API responses.
7. Calculate score, legal balls, sequence and prediction points on the backend.
8. Use database transactions for a delivery and its score update.
9. Use a locked match sequence row to avoid duplicate sequence allocation.
10. Persist balls in MySQL before broadcasting them.
11. Keep AI tasks asynchronous and allow live scoring to work if AI fails.
12. Enforce chat rate limits and moderation on the backend.
13. Handle WebSocket reconnects using sequence-based replay.
14. Do not rely on frontend checks for authorization or business rules.

---

## 13. Testing strategy

### Unit tests
- Ball scoring: normal delivery, wide, no-ball, bye, leg-bye and wicket.
- Over calculation and run rate.
- Sequence allocation.
- Prediction lock and points.
- Chat rate limiting and moderation decisions.
- AI fallback and unsupported-question handling.

### Integration tests
- Signup and login.
- JWT-protected endpoints.
- Match listing and creation.
- Ball persistence and innings score updates.
- Fetch balls after a given sequence.
- WebSocket delivery and reconnect replay.
- Prediction uniqueness and leaderboard.
- Chat rejection and accepted-message broadcast.

### Manual acceptance checks
- Health API returns `{"status":"ok"}`.
- Demo match ID is exactly `demo`.
- Simulator produces at least one ball every three seconds.
- Sequence numbers increase across innings.
- Reconnecting with `since=N` receives every later ball in order.
- One fan cannot predict twice for the same over.
- Predictions lock when the over begins.
- Chat blocks more than 5 messages in 10 seconds.
- Abusive chat is rejected with HTTP 422.
- AI commentary is based on delivery data.
- Ask answers only from stored match facts.

---

## 14. Current implementation progress

This section records the implementation state at the time this guide was written. Update it as each module is completed.

### Completed / verified in the conversation
- Spring Boot project and MySQL database setup.
- Redis installed and responding to `PING`.
- Core JPA entities and repositories created.
- Signup and login with BCrypt and JWT tested successfully.
- Health endpoint implementation provided.
- Match request and response DTO separation.
- Match creation and match listing service/controller implementation.
- Match validation tested; clean centralized error formatting is still pending.
- Demo match `demo` and its first innings created and verified in MySQL.
- Ball request and response DTO separation.
- Ball service implementation drafted.
- Ball listing API implemented and tested; empty array returned as expected.
- Match sequence pessimistic-lock implementation is the current next backend task.

### Still to implement / verify
- Complete and test the locked sequence allocation in `BallServiceImpl`.
- Confirm `Ball.matchId` mapping and database unique constraint `(match_id, seq)`.
- Add proper request validation and cross-field cricket rules.
- Global exception handler and consistent API error responses.
- Scoreboard response/API and run-rate calculation.
- Demo ball simulator.
- WebSocket live broadcast and reconnect replay.
- Redis Pub/Sub for multi-instance delivery.
- Predictions and leaderboard.
- Chat, Redis rate limiting and AI moderation.
- Gemini commentary and grounded Ask.
- React frontend and responsive accessibility.
- JUnit/Mockito tests and Docker deployment.

---

## 15. Recommended implementation order

1. Finish match-wide sequence allocation.
2. Test ball creation and all cricket scoring cases.
3. Implement scoreboard API.
4. Implement simulator.
5. Implement WebSocket broadcast and reconnect replay.
6. Implement predictions and leaderboard.
7. Implement chat, rate limiting and moderation.
8. Implement asynchronous AI commentary and grounded Ask.
9. Build the React match centre and authentication screens.
10. Add global exception handling, automated tests and Docker setup.
11. Run the complete end-to-end acceptance checklist.

**Core design principle:** MySQL is the source of truth for match data. The backend calculates and validates all official match state. WebSocket distributes live updates, Redis supports shared messaging and rate limits, and Gemini adds AI features without becoming responsible for the correctness of the score.
