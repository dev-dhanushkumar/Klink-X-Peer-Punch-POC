# DevMetrics - Setup Guide

This guide will walk you through setting up DevMetrics on your local machine for development.

## 📋 Table of Contents

- [Prerequisites](#prerequisites)
- [GitHub OAuth Setup](#github-oauth-setup)
- [Database Setup](#database-setup)
- [Backend Setup](#backend-setup)
- [Frontend Setup](#frontend-setup)
- [Docker Setup](#docker-setup)
- [Troubleshooting](#troubleshooting)

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17 or higher** - [Download](https://adoptium.net/)
- **Maven 3.8+** - [Download](https://maven.apache.org/download.cgi)
- **Node.js 18+** and npm - [Download](https://nodejs.org/)
- **PostgreSQL 14+** - [Download](https://www.postgresql.org/download/)
- **Git** - [Download](https://git-scm.com/downloads)
- **Docker & Docker Compose** (optional) - [Download](https://www.docker.com/products/docker-desktop)

### Verify Installations

```bash
java -version
mvn -version
node -version
npm -version
psql --version
docker --version
docker-compose --version
```

## GitHub OAuth Setup

1. Go to [GitHub Developer Settings](https://github.com/settings/developers)
2. Click **"New OAuth App"**
3. Fill in the application details:
   - **Application name:** DevMetrics (or your preferred name)
   - **Homepage URL:** `http://localhost:3000`
   - **Authorization callback URL:** `http://localhost:8080/api/github/callback`
4. Click **"Register application"**
5. Note down the **Client ID** and generate a **Client Secret**
6. Keep these credentials safe - you'll need them for environment configuration

## Database Setup

### Option 1: Using PostgreSQL Locally

1. **Install PostgreSQL** (if not already installed)

2. **Create Database and User:**

```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE devmetrics;

# Create user
CREATE USER devmetrics_user WITH PASSWORD 'devmetrics_password';

# Grant privileges
GRANT ALL PRIVILEGES ON DATABASE devmetrics TO devmetrics_user;

# Exit
\q
```

3. **Verify Connection:**

```bash
psql -U devmetrics_user -d devmetrics -h localhost
```

### Option 2: Using Docker

```bash
docker run --name devmetrics-postgres \
  -e POSTGRES_DB=devmetrics \
  -e POSTGRES_USER=devmetrics_user \
  -e POSTGRES_PASSWORD=devmetrics_password \
  -p 5432:5432 \
  -d postgres:15-alpine
```

## Backend Setup

### 1. Navigate to Backend Directory

```bash
cd backend
```

### 2. Configure Environment Variables

Copy the example environment file:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```properties
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/devmetrics
SPRING_DATASOURCE_USERNAME=devmetrics_user
SPRING_DATASOURCE_PASSWORD=devmetrics_password

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-min-256-bits-change-this
JWT_EXPIRATION=86400000

# GitHub OAuth Configuration
GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret
GITHUB_REDIRECT_URI=http://localhost:8080/api/github/callback

# Redis Configuration (Optional)
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# Application Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
```

### 3. Install Dependencies

```bash
./mvnw clean install
```

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

Backend will be available at: `http://localhost:8080`

### 5. Verify Backend is Running

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{"status":"UP"}
```

## Frontend Setup

### 1. Navigate to Frontend Directory

```bash
cd frontend
```

### 2. Configure Environment Variables

Copy the example environment file:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```properties
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_GITHUB_CLIENT_ID=your_github_client_id
```

### 3. Install Dependencies

```bash
npm install
```

### 4. Run the Development Server

```bash
npm start
```

Frontend will be available at: `http://localhost:3000`

The browser should automatically open. If not, navigate to `http://localhost:3000` manually.

## Docker Setup

### Using Docker Compose (Recommended)

1. **Create Environment File:**

Create a `.env` file in the root directory:

```bash
cp .env.example .env
```

Configure with your GitHub OAuth credentials:

```properties
JWT_SECRET=your-super-secret-jwt-key-min-256-bits-change-this
GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret
GITHUB_REDIRECT_URI=http://localhost:8080/api/github/callback
REACT_APP_API_URL=http://localhost:8080/api
```

2. **Build and Start All Services:**

```bash
docker-compose up --build
```

This will start:
- PostgreSQL on `localhost:5432`
- Redis on `localhost:6379`
- Backend on `http://localhost:8080`
- Frontend on `http://localhost:3000`

3. **Stop All Services:**

```bash
docker-compose down
```

4. **Stop and Remove Volumes (Clean Slate):**

```bash
docker-compose down -v
```

### Individual Docker Commands

**Backend Only:**
```bash
cd backend
docker build -t devmetrics-backend .
docker run -p 8080:8080 --env-file .env devmetrics-backend
```

**Frontend Only:**
```bash
cd frontend
docker build -t devmetrics-frontend .
docker run -p 3000:80 devmetrics-frontend
```

## Running Tests

### Backend Tests

```bash
cd backend
./mvnw test
```

### Frontend Tests

```bash
cd frontend
npm test
```

## Development Workflow

### 1. Start Database (if not using Docker Compose)

```bash
# PostgreSQL
sudo service postgresql start

# Redis (optional)
redis-server
```

### 2. Start Backend

```bash
cd backend
./mvnw spring-boot:run
```

### 3. Start Frontend

```bash
cd frontend
npm start
```

### 4. Access the Application

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080/api`
- API Documentation: `http://localhost:8080/swagger-ui.html`

## Troubleshooting

### Port Already in Use

**Backend (8080):**
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

**Frontend (3000):**
```bash
# Find process using port 3000
lsof -i :3000

# Kill the process
kill -9 <PID>
```

### Database Connection Issues

1. **Verify PostgreSQL is running:**
```bash
sudo service postgresql status
```

2. **Check database exists:**
```bash
psql -U postgres -l | grep devmetrics
```

3. **Test connection:**
```bash
psql -U devmetrics_user -d devmetrics -h localhost
```

### Maven Build Failures

1. **Clean and rebuild:**
```bash
./mvnw clean install -U
```

2. **Skip tests if needed:**
```bash
./mvnw clean install -DskipTests
```

### NPM Installation Issues

1. **Clear npm cache:**
```bash
npm cache clean --force
```

2. **Delete node_modules and reinstall:**
```bash
rm -rf node_modules package-lock.json
npm install
```

### Docker Issues

1. **Rebuild containers:**
```bash
docker-compose down
docker-compose build --no-cache
docker-compose up
```

2. **Check container logs:**
```bash
docker-compose logs backend
docker-compose logs frontend
docker-compose logs postgres
```

## Next Steps

- Read the [Architecture Documentation](ARCHITECTURE.md)
- Explore the [API Documentation](API.md)
- Check out the [Backend README](../backend/README.md)
- Check out the [Frontend README](../frontend/README.md)

## Getting Help

If you encounter issues not covered here:

1. Check existing [GitHub Issues](https://github.com/yourusername/devmetrics/issues)
2. Create a new issue with:
   - Your operating system
   - Error messages
   - Steps to reproduce
   - Environment details

Happy coding! 🚀
