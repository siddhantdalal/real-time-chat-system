# Real-Time Chat Platform

A full-stack real-time chat application built with **Spring Boot**, **WebSocket/STOMP**, **Apache Kafka**, **Redis**, and **React**. Supports instant messaging, online presence tracking, typing indicators, and group conversations.

## Architecture

```
  React Frontend (SockJS + STOMP.js)
         │
         ▼
  API Gateway (Spring Cloud Gateway, port 8080)
  JWT Auth + HTTP Routing + WebSocket Passthrough
         │
    ┌────┴────────────────────┐
    ▼            ▼            ▼
Auth Service  Chat Service  Presence Service
 (8081)        (8082)         (8083)
    │            │  │           │
    ▼            ▼  ▼           ▼
PostgreSQL   PostgreSQL  Redis  Redis
             Kafka ──────────►
```

### Services

| Service | Port | Responsibility |
|---------|------|----------------|
| **API Gateway** | 8080 | JWT validation, request routing, WebSocket passthrough |
| **Auth Service** | 8081 | User registration, login, JWT generation, user search |
| **Chat Service** | 8082 | Real-time messaging (WebSocket/STOMP), conversation management, message persistence |
| **Presence Service** | 8083 | Online/offline tracking via Redis, Kafka event consumption |

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17, Spring Boot 3.2, Spring Cloud Gateway |
| **Real-Time** | WebSocket, STOMP Protocol, SockJS |
| **Messaging** | Apache Kafka (cross-service event distribution) |
| **Caching** | Redis (presence tracking, session management) |
| **Database** | PostgreSQL (user data, messages, conversations) |
| **Frontend** | React 18, STOMP.js, SockJS-client, Axios |
| **Auth** | JWT (JJWT 0.12.5), BCrypt password hashing |
| **Containerization** | Docker, Docker Compose |

## Features

- **Instant Messaging** - Send and receive messages in real-time via WebSocket/STOMP
- **Direct Messages & Group Chats** - 1-on-1 conversations and multi-user group channels
- **Online/Offline Presence** - Real-time status indicators backed by Redis
- **Typing Indicators** - See when others are typing with auto-timeout
- **Read Receipts** - Track unread message counts per conversation
- **Message History** - Cursor-based pagination for scrolling through older messages
- **User Search** - Find and start conversations with other users
- **JWT Authentication** - Secure token-based auth across all services and WebSocket connections

## Real-Time Event Flow

```
User sends message via WebSocket (/app/chat.send)
    │
    ├── Chat Service persists to PostgreSQL
    ├── Chat Service publishes ChatEvent to Kafka [chat-events]
    │
    ├── Chat Service (Kafka consumer) broadcasts to STOMP /topic/conversation.{id}
    │   └── All subscribed clients receive the message instantly
    │
    └── Presence Service (Kafka consumer) updates "last active" in Redis
```

**Why Kafka?** If multiple Chat Service instances run behind a load balancer, User A's WebSocket may connect to instance 1 while User B's connects to instance 2. Kafka ensures every instance receives every message to broadcast to its local clients.

## Quick Start

### Prerequisites

- Docker & Docker Compose
- Java 17+ and Maven (for local development)
- Node.js 18+ (for frontend development)

### Run with Docker Compose

```bash
docker-compose up --build
```

This starts all infrastructure (PostgreSQL, Redis, Kafka) and all services. The app is available at:
- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080

### Demo Accounts

| Email | Password |
|-------|----------|
| alice@chat.com | password123 |
| bob@chat.com | password123 |
| charlie@chat.com | password123 |
| admin@chat.com | password123 |

Open two browser tabs, log in as different users, and start chatting!

### Local Development

1. **Start infrastructure:**
   ```bash
   docker-compose up postgres-auth postgres-chat redis zookeeper kafka
   ```

2. **Build and run backend services:**
   ```bash
   mvn clean install -DskipTests
   cd auth-service && mvn spring-boot:run &
   cd chat-service && mvn spring-boot:run &
   cd presence-service && mvn spring-boot:run &
   cd api-gateway && mvn spring-boot:run &
   ```

3. **Start frontend:**
   ```bash
   cd frontend
   npm install
   npm start
   ```

### Run Tests

```bash
mvn test
```

## API Endpoints

### Auth Service
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |
| GET | `/api/users/me` | Get current user profile |
| GET | `/api/users/search?q=` | Search users by name/email |

### Chat Service
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/conversations` | Create a new conversation |
| GET | `/api/conversations` | List user's conversations |
| GET | `/api/conversations/{id}` | Get conversation details |
| GET | `/api/messages/{conversationId}?cursor=&limit=` | Get message history (paginated) |
| PUT | `/api/messages/{conversationId}/read` | Mark messages as read |

### Presence Service
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/presence/online` | List all online user IDs |
| GET | `/api/presence/{userId}` | Check if a user is online |

### WebSocket (STOMP)
| Destination | Direction | Description |
|-------------|-----------|-------------|
| `/app/chat.send` | Client -> Server | Send a message |
| `/app/chat.typing` | Client -> Server | Send typing indicator |
| `/app/chat.read` | Client -> Server | Mark conversation as read |
| `/topic/conversation.{id}` | Server -> Client | Receive new messages |
| `/topic/conversation.{id}.typing` | Server -> Client | Receive typing indicators |
| `/topic/presence` | Server -> Client | Receive online/offline updates |

## Project Structure

```
real-time-chat-system/
├── common/                  # Shared DTOs, events, exceptions, JWT utility
├── api-gateway/             # Spring Cloud Gateway with JWT filter
├── auth-service/            # User authentication and management
├── chat-service/            # WebSocket messaging, Kafka integration
├── presence-service/        # Redis-backed online presence tracking
├── frontend/                # React SPA with STOMP.js WebSocket client
├── docker-compose.yml       # Full-stack container orchestration
└── pom.xml                  # Parent Maven POM
```

## Key Design Decisions

1. **STOMP over raw WebSocket** - Provides topic-based pub/sub, message routing, and header support out of the box
2. **JWT in WebSocket handshake** - Token passed via STOMP CONNECT header, validated by ChannelInterceptor in Chat Service
3. **Kafka for cross-instance broadcasting** - Enables horizontal scaling of Chat Service instances
4. **Separate Presence Service** - Isolates presence as a cross-cutting concern with its own Redis-backed store
5. **Cursor-based pagination** - Uses `createdAt` timestamps instead of offset pagination, which doesn't break when new messages arrive

## Author

**Siddhant Satish Dalal** - Full Stack Java Developer
