# DevMetrics - System Architecture

This document describes the overall architecture, design patterns, and technical decisions for the DevMetrics platform.

## 📋 Table of Contents

- [High-Level Architecture](#high-level-architecture)
- [Backend Architecture](#backend-architecture)
- [Frontend Architecture](#frontend-architecture)
- [Database Design](#database-design)
- [External Integrations](#external-integrations)
- [Security Architecture](#security-architecture)
- [Deployment Architecture](#deployment-architecture)

---

## High-Level Architecture

DevMetrics follows a **3-tier architecture** with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────┐
│                    Client Layer                         │
│  ┌────────────────────────────────────────────────┐    │
│  │         React Frontend (Port 3000)             │    │
│  │  • Components • Pages • State Management       │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────┬───────────────────────────────────┘
                      │ HTTP/REST API
                      │ (JSON)
┌─────────────────────▼───────────────────────────────────┐
│                 Application Layer                       │
│  ┌────────────────────────────────────────────────┐    │
│  │      Spring Boot Backend (Port 8080)           │    │
│  │  • Controllers • Services • Repositories       │    │
│  │  • Security • GitHub Integration               │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────┬───────────────────────────────────┘
                      │ JDBC/JPA
                      │
┌─────────────────────▼───────────────────────────────────┐
│                    Data Layer                           │
│  ┌──────────────────┐      ┌──────────────────┐        │
│  │   PostgreSQL     │      │      Redis       │        │
│  │   (Port 5432)    │      │   (Port 6379)    │        │
│  │   Primary DB     │      │   Cache Layer    │        │
│  └──────────────────┘      └──────────────────┘        │
└─────────────────────────────────────────────────────────┘
                      │
                      │ HTTPS/REST
                      │
┌─────────────────────▼───────────────────────────────────┐
│               External Services                         │
│  ┌────────────────────────────────────────────────┐    │
│  │           GitHub REST API v3                   │    │
│  │  • OAuth • Repositories • Commits • Languages  │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

---

## Backend Architecture

### Layered Architecture (Feature-Based)

The backend follows **Domain-Driven Design (DDD)** with feature-based package organization:

```
com.devmetrics
├── config/                    # Application configuration
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   ├── RedisConfig.java
│   └── SwaggerConfig.java
│
├── auth/                      # Authentication feature
│   ├── controller/
│   │   └── AuthController.java
│   ├── service/
│   │   ├── AuthService.java
│   │   └── JwtService.java
│   ├── repository/
│   │   └── UserRepository.java
│   ├── model/
│   │   └── User.java
│   └── dto/
│       ├── LoginRequest.java
│       ├── RegisterRequest.java
│       └── AuthResponse.java
│
├── github/                    # GitHub integration feature
│   ├── controller/
│   │   └── GitHubController.java
│   ├── service/
│   │   ├── GitHubOAuthService.java
│   │   ├── GitHubSyncService.java
│   │   └── GitHubApiClient.java
│   ├── repository/
│   │   ├── GitHubAccountRepository.java
│   │   └── RepositoryRepository.java
│   ├── model/
│   │   ├── GitHubAccount.java
│   │   └── Repository.java
│   └── dto/
│       └── GitHubCallbackDto.java
│
├── analytics/                 # Analytics feature
│   ├── controller/
│   │   └── AnalyticsController.java
│   ├── service/
│   │   ├── ContributionService.java
│   │   ├── LanguageStatsService.java
│   │   └── CommitTrendsService.java
│   ├── repository/
│   │   ├── CommitRepository.java
│   │   └── LanguageStatsRepository.java
│   ├── model/
│   │   ├── Commit.java
│   │   └── LanguageStats.java
│   └── dto/
│       ├── DashboardOverviewDto.java
│       ├── ContributionDataDto.java
│       └── LanguageStat Dto.java
│
├── profile/                   # User profile feature
│   ├── controller/
│   │   └── ProfileController.java
│   ├── service/
│   │   └── ProfileService.java
│   └── dto/
│       └── ProfileDto.java
│
├── common/                    # Shared utilities
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   └── UnauthorizedException.java
│   ├── util/
│   │   ├── DateUtils.java
│   │   └── ValidationUtils.java
│   └── dto/
│       ├── ApiResponse.java
│       └── ErrorResponse.java
│
└── DevMetricsApplication.java # Main application class
```

### Design Patterns Used

1. **Repository Pattern** - Data access abstraction
2. **Service Layer Pattern** - Business logic encapsulation
3. **DTO Pattern** - Data transfer between layers
4. **Factory Pattern** - Object creation (JWT tokens, responses)
5. **Strategy Pattern** - Different sync strategies for GitHub data
6. **Observer Pattern** - Event-driven sync notifications

### Key Technologies

- **Spring Boot 3.x** - Application framework
- **Spring Security** - Authentication & authorization
- **Spring Data JPA** - Database access
- **Hibernate** - ORM framework
- **Lombok** - Boilerplate code reduction
- **MapStruct** - DTO mapping
- **Swagger/OpenAPI** - API documentation

---

## Frontend Architecture

### Component-Based Architecture

```
src/
├── components/                # Reusable components
│   ├── auth/
│   │   ├── LoginForm.jsx
│   │   ├── RegisterForm.jsx
│   │   └── PrivateRoute.jsx
│   ├── dashboard/
│   │   ├── StatsCard.jsx
│   │   ├── ContributionHeatmap.jsx
│   │   └── LanguageChart.jsx
│   ├── analytics/
│   │   ├── CommitTrendChart.jsx
│   │   └── ActiveHoursChart.jsx
│   ├── common/
│   │   ├── Navbar.jsx
│   │   ├── Sidebar.jsx
│   │   ├── LoadingSpinner.jsx
│   │   └── ErrorBoundary.jsx
│   └── layout/
│       ├── MainLayout.jsx
│       └── AuthLayout.jsx
│
├── pages/                     # Page components
│   ├── Landing.jsx
│   ├── Login.jsx
│   ├── Register.jsx
│   ├── Dashboard.jsx
│   ├── Analytics.jsx
│   └── Profile.jsx
│
├── services/                  # API services
│   ├── api.js                # Axios instance
│   ├── authService.js
│   ├── githubService.js
│   └── analyticsService.js
│
├── context/                   # React Context
│   ├── AuthContext.jsx
│   └── ThemeContext.jsx
│
├── hooks/                     # Custom hooks
│   ├── useAuth.js
│   ├── useAnalytics.js
│   └── useDebounce.js
│
├── utils/                     # Utility functions
│   ├── dateUtils.js
│   ├── formatters.js
│   └── validators.js
│
├── constants/                 # Constants
│   └── index.js
│
├── App.jsx                    # Root component
└── index.js                   # Entry point
```

### State Management

Using **React Context API** for global state:

- **AuthContext** - User authentication state
- **ThemeContext** - UI theme preferences

For complex state, consider Redux Toolkit in future iterations.

### Routing Structure

```javascript
/                          → Landing Page
/login                     → Login Page
/register                  → Registration Page
/dashboard                 → Main Dashboard (Protected)
/analytics                 → Analytics Pages (Protected)
  ├── /analytics/contributions
  ├── /analytics/languages
  └── /analytics/repositories
/profile                   → User Profile (Protected)
/github/callback           → OAuth Callback Handler
```

---

## Database Design

### Entity Relationship Diagram

```
┌─────────────────┐
│     Users       │
│─────────────────│
│ id (PK)         │──┐
│ username        │  │
│ email           │  │
│ password_hash   │  │
│ created_at      │  │
│ updated_at      │  │
└─────────────────┘  │
                     │ 1:1
                     │
       ┌─────────────▼──────────────┐
       │    GitHub Accounts         │
       │────────────────────────────│
       │ id (PK)                    │──┐
       │ user_id (FK)               │  │
       │ github_username            │  │
       │ github_user_id             │  │
       │ access_token               │  │
       │ connected_at               │  │
       │ last_synced_at             │  │
       └────────────────────────────┘  │ 1:N
                                       │
              ┌────────────────────────┴──────────┐
              │                                   │
┌─────────────▼────────────┐      ┌──────────────▼────────────┐
│     Repositories         │      │    Language Stats         │
│──────────────────────────│      │───────────────────────────│
│ id (PK)                  │──┐   │ id (PK)                   │
│ github_account_id (FK)   │  │   │ github_account_id (FK)    │
│ repo_name                │  │   │ language                  │
│ github_repo_id           │  │   │ bytes_count               │
│ description              │  │   │ percentage                │
│ language                 │  │   │ calculated_at             │
│ stars_count              │  │   └───────────────────────────┘
│ forks_count              │  │
│ is_private               │  │
│ created_at               │  │
│ updated_at               │  │
└──────────────────────────┘  │ 1:N
                              │
                ┌─────────────▼─────────────┐
                │        Commits            │
                │───────────────────────────│
                │ id (PK)                   │
                │ repository_id (FK)        │
                │ commit_sha                │
                │ message                   │
                │ author_name               │
                │ author_email              │
                │ committed_at              │
                │ additions                 │
                │ deletions                 │
                │ total_changes             │
                └───────────────────────────┘
```

### Indexing Strategy

```sql
-- Frequently queried columns
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_github_accounts_user_id ON github_accounts(user_id);
CREATE INDEX idx_repositories_github_account_id ON repositories(github_account_id);
CREATE INDEX idx_commits_repository_id ON commits(repository_id);
CREATE INDEX idx_commits_committed_at ON commits(committed_at);
CREATE INDEX idx_language_stats_github_account_id ON language_stats(github_account_id);

-- Unique constraints
CREATE UNIQUE INDEX idx_commits_sha ON commits(commit_sha);
CREATE UNIQUE INDEX idx_github_accounts_github_user_id ON github_accounts(github_user_id);
```

---

## External Integrations

### GitHub OAuth Flow

```
User                Frontend          Backend           GitHub
 │                     │                 │                 │
 │  Click "Connect"    │                 │                 │
 ├────────────────────>│                 │                 │
 │                     │  GET /github/   │                 │
 │                     │     connect     │                 │
 │                     ├────────────────>│                 │
 │                     │                 │  Redirect to    │
 │                     │                 │  OAuth page     │
 │                     │                 ├────────────────>│
 │                     │                 │                 │
 │                 User authorizes app                     │
 │<────────────────────────────────────────────────────────│
 │                     │                 │  Redirect with  │
 │                     │                 │  code           │
 │                     │                 │<────────────────│
 │                     │                 │                 │
 │                     │                 │  Exchange code  │
 │                     │                 │  for token      │
 │                     │                 ├────────────────>│
 │                     │                 │  Access Token   │
 │                     │                 │<────────────────│
 │                     │                 │                 │
 │                     │  Redirect to    │                 │
 │                     │  dashboard      │                 │
 │                     │<────────────────│                 │
 │  Display Dashboard  │                 │                 │
 │<────────────────────│                 │                 │
```

### GitHub API Integration

**Rate Limiting Strategy:**
- Cache responses for 1 hour minimum
- Use conditional requests with ETags
- Implement exponential backoff
- Queue sync operations

**Data Sync Strategy:**
1. **Initial Sync** - Fetch all repositories and recent commits
2. **Incremental Sync** - Fetch only new data since last sync
3. **Background Jobs** - Scheduled sync every 6 hours
4. **Manual Sync** - User-triggered, rate-limited to 10/hour

---

## Security Architecture

### Authentication Flow

```
1. User registers/logs in
2. Backend validates credentials
3. Backend generates JWT token
4. Token sent to frontend
5. Frontend stores token (localStorage/sessionStorage)
6. Frontend includes token in Authorization header
7. Backend validates token on each request
```

### Security Measures

1. **Password Security**
   - BCrypt hashing (strength: 12)
   - Minimum 8 characters, complexity requirements

2. **JWT Security**
   - RS256 algorithm
   - 24-hour expiration
   - Refresh token rotation
   - Token blacklisting on logout

3. **API Security**
   - CORS configuration
   - CSRF protection
   - Rate limiting
   - Input validation
   - SQL injection prevention (JPA/Hibernate)

4. **Data Security**
   - Encrypted GitHub tokens at rest
   - HTTPS enforcement
   - Environment variable protection

---

## Deployment Architecture

### Docker Compose (Development)

```
┌──────────────────────────────────────────────┐
│           Docker Network                      │
│                                               │
│  ┌────────────┐  ┌────────────┐             │
│  │  Frontend  │  │  Backend   │             │
│  │  (nginx)   │  │ (Java 17)  │             │
│  │  :3000     │  │   :8080    │             │
│  └─────┬──────┘  └──────┬─────┘             │
│        │                 │                    │
│        │         ┌───────▼──────┐            │
│        │         │  PostgreSQL  │            │
│        │         │    :5432     │            │
│        │         └──────────────┘            │
│        │         ┌──────────────┐            │
│        └────────>│    Redis     │            │
│                  │    :6379     │            │
│                  └──────────────┘            │
└──────────────────────────────────────────────┘
```

### Production Deployment

**Backend (Railway/Render):**
- Auto-scaling based on load
- Health checks via Spring Actuator
- Environment variable management
- PostgreSQL managed instance
- Redis managed instance

**Frontend (Vercel/Netlify):**
- CDN distribution
- Automatic HTTPS
- Environment variable injection
- Continuous deployment from Git

---

## Performance Considerations

1. **Caching Strategy**
   - Redis for GitHub API responses
   - JPA second-level cache (Hibernate)
   - Frontend component memoization

2. **Database Optimization**
   - Proper indexing
   - Query optimization
   - Connection pooling (HikariCP)
   - Pagination for large datasets

3. **API Optimization**
   - Lazy loading
   - Response compression (gzip)
   - CDN for static assets
   - Database query batching

---

## Monitoring & Logging

1. **Backend Monitoring**
   - Spring Actuator endpoints
   - Application metrics
   - Error tracking
   - Performance monitoring

2. **Frontend Monitoring**
   - Error boundaries
   - Console error tracking
   - Performance metrics (Core Web Vitals)

3. **Logging**
   - Structured logging (Logback)
   - Log levels (ERROR, WARN, INFO, DEBUG)
   - Log aggregation (future: ELK stack)

---

## Future Enhancements

1. **Scalability**
   - Microservices architecture
   - Message queue (RabbitMQ/Kafka)
   - Distributed caching

2. **Features**
   - WebSocket for real-time updates
   - GraphQL API
   - Mobile app (React Native)
   - Team collaboration features

3. **DevOps**
   - Kubernetes deployment
   - CI/CD pipeline improvements
   - Infrastructure as Code (Terraform)
   - Automated testing (E2E)

---

This architecture is designed to be **scalable**, **maintainable**, and **secure** while following industry best practices.
