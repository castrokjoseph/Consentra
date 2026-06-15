# Consentra

**Build consistency. Prove discipline. Become intentional.**

Consentra is a personal consistency and behavioral tracking platform designed to help people build intentional habits, maintain discipline, and visually measure long-term consistency.

## Project Structure

```
app/
├── apps/
│   ├── mobile/          # React Native + Expo mobile app
│   └── web/             # Next.js web app (future)
├── packages/
│   ├── ui/              # Shared UI components
│   ├── types/           # Shared TypeScript types
│   ├── api/             # Shared API client
│   └── utils/           # Shared utilities
├── backend/             # Spring Boot backend
└── database/
    └── migrations/      # PostgreSQL migrations
```

## Tech Stack

### Frontend
- **Mobile**: React Native + Expo
- **Web**: Next.js (planned)
- **State Management**: Zustand
- **Data Fetching**: TanStack Query
- **Styling**: NativeWind (Tailwind CSS)
- **Authentication**: Clerk

### Backend
- **Framework**: Spring Boot 3.2
- **Language**: Java 21
- **Database**: PostgreSQL
- **Cache**: Redis
- **API Documentation**: OpenAPI/Swagger

## Getting Started

### Prerequisites

- Node.js 20+
- Java 21+
- Docker & Docker Compose
- Yarn 4+
- Expo CLI

### 1. Start Infrastructure

```bash
cd app
docker-compose up -d
```

This starts PostgreSQL and Redis.

### 2. Backend Setup

```bash
cd backend

# Copy environment file
cp .env.example .env

# Edit .env with your Clerk credentials

# Run with Maven
./mvnw spring-boot:run
```

The backend will be available at `http://localhost:8080/api`

API documentation: `http://localhost:8080/api/swagger-ui.html`

### 3. Mobile App Setup

```bash
cd apps/mobile

# Install dependencies
yarn install

# Copy environment file
cp .env.example .env.local

# Add your Clerk publishable key to .env.local

# Start Expo
yarn start
```

### 4. Run Database Migrations

Migrations are automatically applied by Flyway when the backend starts.

To run manually:

```bash
# Copy migration files to backend
cp -r database/migrations/* backend/src/main/resources/db/migration/
```

## Environment Variables

### Backend (.env)

```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=consentra
DB_USERNAME=postgres
DB_PASSWORD=postgres

CLERK_PUBLISHABLE_KEY=pk_test_xxxxx
CLERK_SECRET_KEY=sk_test_xxxxx
CLERK_JWKS_URL=https://your-clerk-domain.clerk.accounts.dev/.well-known/jwks.json
CLERK_ISSUER=https://your-clerk-domain.clerk.accounts.dev
```

### Mobile (.env.local)

```
EXPO_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_test_xxxxx
EXPO_PUBLIC_API_URL=http://localhost:8080/api
```

## API Endpoints

### Authentication
All endpoints (except health) require Bearer token authentication.

### Phase 1 APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/health` | Health check |
| GET | `/v1/users/me` | Get current user |
| PUT | `/v1/users/me` | Update user profile |
| GET | `/v1/dashboard` | Get dashboard data |
| GET | `/v1/activities` | List activities |
| POST | `/v1/activities` | Create activity |
| GET | `/v1/activities/:id` | Get activity |
| PUT | `/v1/activities/:id` | Update activity |
| DELETE | `/v1/activities/:id` | Delete activity |
| POST | `/v1/activities/:id/log` | Log activity completion |

## Development

### Running Tests

```bash
# Backend
cd backend
./mvnw test

# Frontend
cd apps/mobile
yarn test
```

### Code Style

- Backend: Follow Spring Boot conventions
- Frontend: ESLint + Prettier

## Phase 1 Features

- [x] User authentication (Clerk)
- [x] Activity management (CRUD)
- [x] Sub-activity support
- [x] Activity logging
- [x] Streak tracking
- [x] Dashboard with overview stats
- [x] Basic analytics
- [ ] Reminder system
- [ ] Push notifications

## License

Private - All rights reserved

## Team

Built with intentionality by the Consentra team.
