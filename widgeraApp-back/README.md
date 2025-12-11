# LLM Structured Response Application

A full-stack application that allows users to submit prompts and images to an LLM and receive structured responses based on custom-defined fields.

## Tech Stack

- **Backend**: Spring Boot 3.3.2, Java 17, PostgreSQL
- **Frontend**: React
- **Database**: PostgreSQL 15
- **LLM Provider**: OpenAI (configurable)
- **Deployment**: Docker Compose

## Project Structure

```
widgeraApp-back/
├── backend/                 # Spring Boot backend
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/app/
│   │       │   ├── auth/      # Authentication & JWT
│   │       │   ├── user/      # User entity & repository
│   │       │   ├── image/     # Image entity & deduplication
│   │       │   ├── run/       # LLM run execution & history
│   │       │   ├── upload/    # Image upload signing
│   │       │   ├── config/    # Security & CORS config
│   │       │   └── common/     # Exception handlers
│   │       └── resources/
│   │           ├── application.yml
│   │           └── db/migration/  # Flyway migrations
│   ├── Dockerfile
│   └── pom.xml
└── docker-compose.yml

my-app/                      # React frontend
├── src/
│   ├── components/
│   │   ├── Login.js
│   │   ├── Register.js
│   │   └── MainApp.js       # Main interface
│   ├── App.js
│   └── apiClient.js         # API helper
└── .env                     # Frontend config (create manually)
```

## Prerequisites

- Docker Desktop installed and running
- Node.js and npm (for frontend)
- (Optional) OpenAI API key for real LLM responses

## Quick Start

### 1. Backend Setup

Navigate to the backend directory:

```bash
cd widgeraApp-back
```

#### Option A: Docker Compose (Recommended)

```bash
docker compose up --build
```

This will:
- Start PostgreSQL database on port 5432
- Build and start Spring Boot backend on port 8080
- Run database migrations automatically

#### Option B: Local Development

1. Ensure PostgreSQL is running locally
2. Set environment variables (see Configuration section)
3. Run:
```bash
cd backend
mvn spring-boot:run
```

### 2. Frontend Setup

Navigate to the frontend directory:

```bash
cd ../my-app
```

1. Create `.env` file in the root:
```env
REACT_APP_API_BASE=http://localhost:8080/api
```

2. Install dependencies (if not already done):
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

Frontend will be available at `http://localhost:3000`

## Configuration

### Backend Environment Variables

The backend can be configured via environment variables in `docker-compose.yml` or system environment:

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://db:5432/llmapp` | Database connection URL |
| `DB_USER` | `llmapp` | Database username |
| `DB_PASSWORD` | `llmapp` | Database password |
| `JWT_SECRET` | `change-me` | **IMPORTANT**: Change this in production! |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Allowed CORS origins |
| `LLM_API_KEY` | (empty) | OpenAI API key for real LLM responses |
| `LLM_MODEL` | `gpt-4o-mini` | LLM model to use |
| `CACHE_ENABLED` | `true` | Enable response caching |
| `CACHE_TTL_SECONDS` | `600` | Cache TTL in seconds (10 minutes) |

### Frontend Environment Variables

| Variable | Description |
|----------|-------------|
| `REACT_APP_API_BASE` | Backend API base URL (default: `http://localhost:8080/api`) |

## Features

### Core Features

✅ **Authentication**
- User registration with username and password
- Login with JWT token-based authentication
- Secure password hashing (BCrypt)

✅ **Main Interface**
- Prompt input field
- Dynamic field structure builder (add custom fields with string/number types)
- Optional image upload with deduplication
- Structured output display

✅ **LLM Integration**
- Configurable LLM provider (OpenAI by default)
- Structured output based on user-defined schema
- Response validation and type coercion

✅ **Image Management**
- Per-user image deduplication (prevents duplicate uploads)
- Image hash-based storage

✅ **History**
- View past runs with prompts, images, and outputs
- Paginated history endpoint

### Optional Features

✅ **Caching**
- In-memory response caching
- Configurable TTL
- Cache key based on prompt + schema + image

## API Endpoints

### Authentication

- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Uploads

- `POST /api/uploads/sign` - Get upload URL for image (with deduplication)

### Runs

- `POST /api/runs` - Submit prompt and get structured LLM response
- `GET /api/runs` - Get user's run history (paginated)

All endpoints except `/api/auth/*` require JWT authentication.

## Database Schema

The application uses Flyway for database migrations. Initial schema includes:

- `users` - User accounts
- `images` - Uploaded images with deduplication
- `runs` - LLM execution history

## Development

### Running Tests

```bash
cd backend
mvn test
```

### Database Migrations

Migrations are automatically applied on startup via Flyway. To add a new migration:

1. Create file: `backend/src/main/resources/db/migration/V{version}__{description}.sql`
2. Restart the application

## Troubleshooting

### Backend won't start

1. Ensure Docker Desktop is running
2. Check if port 8080 is available
3. Verify PostgreSQL container is healthy: `docker ps`

### Frontend can't connect to backend

1. Verify `.env` file exists with `REACT_APP_API_BASE=http://localhost:8080/api`
2. Ensure backend is running on port 8080
3. Check browser console for CORS errors (verify `CORS_ALLOWED_ORIGINS`)

### LLM returns mock responses

- Set `LLM_API_KEY` environment variable with a valid OpenAI API key
- Restart the backend container

## Production Deployment

### Security Checklist

- [ ] Change `JWT_SECRET` to a strong random value (at least 32 characters)
- [ ] Use strong database passwords
- [ ] Enable HTTPS
- [ ] Configure proper CORS origins
- [ ] Set up proper logging and monitoring
- [ ] Use environment variables for all secrets

### Docker Compose Production

1. Update `docker-compose.yml` with production values
2. Use Docker secrets or environment files for sensitive data
3. Consider adding nginx reverse proxy
4. Set up database backups

## License

This project is for educational/demonstration purposes.

