# DevMetrics Backend

This is the backend service for the DevMetrics Developer Analytics Platform, built with Spring Boot.

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+
- Redis (optional, for caching)

### Installation

1. **Clone the repository:**

```bash
git clone https://github.com/yourusername/devmetrics.git
cd devmetrics/backend
```

2. **Configure environment variables:**

```bash
cp .env.example .env
```

Edit `.env` with your actual configuration values.

3. **Install dependencies:**

```bash
./mvnw clean install
```

4. **Run the application:**

```bash
./mvnw spring-boot:run
```

The backend will start on `http://localhost:8080`

## 📁 Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/devmetrics/
│   │   │   ├── auth/              # Authentication module
│   │   │   ├── github/            # GitHub integration
│   │   │   ├── analytics/         # Analytics module
│   │   │   ├── profile/           # User profile
│   │   │   ├── config/            # Configuration classes
│   │   │   ├── common/            # Shared utilities
│   │   │   └── DevMetricsApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-docker.properties
│   └── test/
│       └── java/com/devmetrics/   # Unit and integration tests
├── pom.xml
├── Dockerfile
├── .env.example
└── README.md
```

## 🏗️ Architecture

The backend follows a **feature-based (domain-driven)** architecture:

- **auth/** - User authentication and JWT management
- **github/** - GitHub OAuth and API integration
- **analytics/** - Data analytics and statistics
- **profile/** - User profile management
- **common/** - Shared utilities, exceptions, and DTOs
- **config/** - Application configuration (Security, CORS, OpenAPI)

## 🔧 Configuration

### Database

Configure PostgreSQL connection in `.env`:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/devmetrics
SPRING_DATASOURCE_USERNAME=devmetrics_user
SPRING_DATASOURCE_PASSWORD=devmetrics_password
```

### GitHub OAuth

1. Create a GitHub OAuth App: https://github.com/settings/developers
2. Configure credentials in `.env`:

```properties
GITHUB_CLIENT_ID=your_client_id
GITHUB_CLIENT_SECRET=your_client_secret
GITHUB_REDIRECT_URI=http://localhost:8080/api/github/callback
```

### JWT

Configure JWT secret in `.env`:

```properties
JWT_SECRET=your-256-bit-secret-key
JWT_EXPIRATION=86400000
```

## 📚 API Documentation

Once the application is running, access interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## 🧪 Testing

### Run all tests

```bash
./mvnw test
```

### Run with coverage

```bash
./mvnw test jacoco:report
```

Coverage report will be available at `target/site/jacoco/index.html`

### Run specific test class

```bash
./mvnw test -Dtest=UserServiceTest
```

## 🐳 Docker

### Build Docker image

```bash
docker build -t devmetrics-backend .
```

### Run with Docker Compose

```bash
cd ..
docker-compose up backend
```

## 🔍 Code Quality

### Run Checkstyle

```bash
./mvnw checkstyle:check
```

### Run SpotBugs

```bash
./mvnw spotbugs:check
```

## 📊 Monitoring

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

## 🛠️ Development

### Hot Reload

Spring Boot DevTools is included for hot reload during development. Just rebuild the project and changes will be automatically applied.

### Database Migrations

The application uses Hibernate's `ddl-auto=update` for development. For production, consider using Flyway or Liquibase for database migrations.

## 🚀 Deployment

### Build for Production

```bash
./mvnw clean package -DskipTests
```

The JAR file will be in `target/devmetrics-backend-1.0.0.jar`

### Run Production Build

```bash
java -jar target/devmetrics-backend-1.0.0.jar
```

## 📝 Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/devmetrics` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `devmetrics_user` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `devmetrics_password` |
| `JWT_SECRET` | JWT signing secret | (required) |
| `GITHUB_CLIENT_ID` | GitHub OAuth client ID | (required) |
| `GITHUB_CLIENT_SECRET` | GitHub OAuth client secret | (required) |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `http://localhost:3000` |

## 🤝 Contributing

1. Create a feature branch
2. Make your changes
3. Add tests
4. Run tests and code quality checks
5. Submit a pull request

## 📄 License

MIT License - see LICENSE file for details

## 🆘 Troubleshooting

### Port 8080 already in use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

### Database connection failed

- Ensure PostgreSQL is running
- Verify credentials in `.env`
- Check if database `devmetrics` exists

### Maven build errors

```bash
# Clean and rebuild
./mvnw clean install -U
```

## 📞 Support

For issues and questions:
- Open an issue on GitHub
- Check existing documentation
- Review API documentation at `/swagger-ui.html`
