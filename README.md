# DevMetrics - Developer Analytics Platform

![DevMetrics Logo](docs/assets/logo.png)

A full-stack web application that helps developers track and visualize their coding productivity by analyzing GitHub activity, providing insights into coding patterns, language usage, and contribution trends.

## 🚀 Features

- **User Authentication** - Secure sign up/login with JWT-based session management
- **GitHub Integration** - OAuth connection to fetch repositories, commits, and statistics
- **Analytics Dashboard** - Contribution heatmap, language usage charts, and commit trends
- **Profile Management** - Manage connected accounts and user preferences
- **Goal Tracking** - Set and track daily/weekly commit goals (Coming Soon)
- **Reports & Exports** - Generate PDF reports and export data (Coming Soon)

## 🏗️ Technology Stack

### Backend
- **Framework:** Spring Boot 3.x
- **Language:** Java 17+
- **Database:** PostgreSQL
- **Caching:** Redis (optional)
- **Authentication:** Spring Security + JWT
- **API Docs:** Swagger/OpenAPI

### Frontend
- **Framework:** React 18
- **Styling:** Tailwind CSS
- **Charts:** Recharts
- **State Management:** Context API
- **HTTP Client:** Axios
- **Routing:** React Router

### DevOps
- **Containerization:** Docker & Docker Compose
- **CI/CD:** GitHub Actions
- **Deployment:** Railway/Render (backend), Vercel/Netlify (frontend)

## 📋 Prerequisites

- **Java 17+**
- **Node.js 18+** and npm/yarn
- **PostgreSQL 14+**
- **Docker & Docker Compose** (optional, for containerized setup)
- **GitHub Account** (for OAuth integration)

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/devmetrics.git
cd devmetrics
```

### 2. Environment Configuration

Copy the example environment files and configure them:

```bash
# Backend
cp backend/.env.example backend/.env

# Frontend
cp frontend/.env.example frontend/.env
```

Update the `.env` files with your credentials (database, GitHub OAuth, JWT secret, etc.)

### 3. Using Docker Compose (Recommended)

```bash
docker-compose up --build
```

This will start:
- Backend API on `http://localhost:8080`
- Frontend on `http://localhost:3000`
- PostgreSQL on `localhost:5432`
- Redis on `localhost:6379` (optional)

### 4. Manual Setup

#### Backend

```bash
cd backend
./mvnw clean install
./mvnw spring-boot:run
```

Backend will run on `http://localhost:8080`

#### Frontend

```bash
cd frontend
npm install
npm start
```

Frontend will run on `http://localhost:3000`

## 📚 Documentation

- [Setup Guide](docs/SETUP.md) - Detailed setup instructions
- [API Documentation](docs/API.md) - REST API endpoints and examples
- [Architecture](docs/ARCHITECTURE.md) - System architecture and diagrams
- [Backend README](backend/README.md) - Backend-specific documentation
- [Frontend README](frontend/README.md) - Frontend-specific documentation

## 🔧 Development

### Project Structure

```
devmetrics/
├── backend/          # Spring Boot application
├── frontend/         # React application
├── docs/            # Documentation
├── .github/         # GitHub Actions workflows
└── docker-compose.yml
```

### Running Tests

```bash
# Backend tests
cd backend
./mvnw test

# Frontend tests
cd frontend
npm test
```

### Code Quality

```bash
# Backend - Run checkstyle
cd backend
./mvnw checkstyle:check

# Frontend - Run ESLint
cd frontend
npm run lint
```

## 🌐 API Endpoints

See [API Documentation](docs/API.md) for complete API reference.

**Base URL:** `http://localhost:8080/api`

### Key Endpoints

- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/github/connect` - Initiate GitHub OAuth
- `GET /api/analytics/overview` - Get dashboard overview
- `GET /api/analytics/contributions` - Get contribution heatmap data

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Your Name** - [GitHub Profile](https://github.com/yourusername)

## 🙏 Acknowledgments

- GitHub API for providing comprehensive developer data
- Spring Boot and React communities
- All contributors and supporters

## 📧 Contact

For questions or support, please open an issue or contact [your.email@example.com](mailto:your.email@example.com)

---

**Built with ❤️ by developers, for developers**
