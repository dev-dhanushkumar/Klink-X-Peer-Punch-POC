# DevMetrics - Developer Analytics Platform
## Complete Implementation Guide

---

## 📋 Project Overview

**DevMetrics** is a full-stack web application that helps developers track and visualize their coding productivity by analyzing GitHub activity, providing insights into coding patterns, language usage, and contribution trends.

---

## 🎯 Core Features (MVP)

### Phase 1 - Essential Features
1. **User Authentication**
   - Sign up / Login with email
   - OAuth integration with GitHub
   - JWT-based session management

2. **GitHub Integration**
   - Connect GitHub account
   - Fetch user repositories
   - Analyze commit history
   - Language statistics

3. **Analytics Dashboard**
   - Contribution heatmap (calendar view)
   - Language usage pie/bar chart
   - Commit frequency trends (last 30/90/365 days)
   - Repository statistics
   - Active coding hours analysis

4. **Profile Management**
   - View connected accounts
   - Disconnect/reconnect GitHub
   - User preferences

### Phase 2 - Advanced Features (Optional)
5. **Goal Setting & Tracking**
   - Set daily/weekly commit goals
   - Track achievement progress
   - Streak counter

6. **Reports & Exports**
   - Generate PDF reports
   - Export data as CSV
   - Share dashboard publicly

---

## 🏗️ Technology Stack

### Backend
- **Framework:** Spring Boot 3.x
- **Language:** Java 17+
- **Database:** PostgreSQL
- **Caching:** Redis (optional for GitHub API responses)
- **Authentication:** Spring Security + JWT
- **API Documentation:** Swagger/OpenAPI

### Frontend
- **Framework:** React 18
- **State Management:** Redux Toolkit or Context API
- **Charts:** Recharts or Chart.js
- **UI Library:** Material-UI or Tailwind CSS
- **HTTP Client:** Axios
- **Routing:** React Router

### External APIs
- **GitHub REST API v3**
- **GitHub GraphQL API** (for advanced queries)

### DevOps
- **Containerization:** Docker
- **Version Control:** Git + GitHub
- **Deployment:** Railway/Render (backend), Vercel/Netlify (frontend)

---

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### GitHub Accounts Table
```sql
CREATE TABLE github_accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    github_username VARCHAR(100) NOT NULL,
    github_user_id BIGINT UNIQUE NOT NULL,
    access_token VARCHAR(255) NOT NULL,
    token_type VARCHAR(50),
    scope TEXT,
    connected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_synced_at TIMESTAMP,
    UNIQUE(user_id, github_username)
);
```

### Repositories Table
```sql
CREATE TABLE repositories (
    id BIGSERIAL PRIMARY KEY,
    github_account_id BIGINT REFERENCES github_accounts(id) ON DELETE CASCADE,
    repo_name VARCHAR(255) NOT NULL,
    repo_full_name VARCHAR(500) NOT NULL,
    github_repo_id BIGINT UNIQUE NOT NULL,
    description TEXT,
    language VARCHAR(50),
    stars_count INT DEFAULT 0,
    forks_count INT DEFAULT 0,
    is_private BOOLEAN DEFAULT false,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    last_commit_at TIMESTAMP
);
```

### Commits Table
```sql
CREATE TABLE commits (
    id BIGSERIAL PRIMARY KEY,
    repository_id BIGINT REFERENCES repositories(id) ON DELETE CASCADE,
    commit_sha VARCHAR(255) UNIQUE NOT NULL,
    message TEXT,
    author_name VARCHAR(255),
    author_email VARCHAR(255),
    committed_at TIMESTAMP NOT NULL,
    additions INT DEFAULT 0,
    deletions INT DEFAULT 0,
    total_changes INT DEFAULT 0
);
```

### Language Statistics Table
```sql
CREATE TABLE language_stats (
    id BIGSERIAL PRIMARY KEY,
    github_account_id BIGINT REFERENCES github_accounts(id) ON DELETE CASCADE,
    language VARCHAR(100) NOT NULL,
    bytes_count BIGINT DEFAULT 0,
    percentage DECIMAL(5,2),
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(github_account_id, language)
);
```

### User Analytics Cache Table
```sql
CREATE TABLE analytics_cache (
    id BIGSERIAL PRIMARY KEY,
    github_account_id BIGINT REFERENCES github_accounts(id) ON DELETE CASCADE,
    cache_key VARCHAR(255) NOT NULL,
    cache_data JSONB NOT NULL,
    cached_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    UNIQUE(github_account_id, cache_key)
);
```

---

## 🔧 Backend API Endpoints

### Authentication Endpoints
```
POST   /api/auth/register          - Register new user
POST   /api/auth/login             - Login user
POST   /api/auth/logout            - Logout user
GET    /api/auth/me                - Get current user
POST   /api/auth/refresh-token     - Refresh JWT token
```

### GitHub Integration Endpoints
```
GET    /api/github/connect         - Initiate GitHub OAuth
GET    /api/github/callback        - OAuth callback handler
POST   /api/github/disconnect      - Disconnect GitHub account
GET    /api/github/status          - Check connection status
POST   /api/github/sync            - Trigger manual sync
```

### Analytics Endpoints
```
GET    /api/analytics/overview              - Dashboard overview
GET    /api/analytics/contributions         - Contribution heatmap data
GET    /api/analytics/languages             - Language statistics
GET    /api/analytics/commit-trends         - Commit frequency over time
GET    /api/analytics/repositories          - Repository list with stats
GET    /api/analytics/active-hours          - Most active coding hours
GET    /api/analytics/streak                - Current commit streak
```

### Repository Endpoints
```
GET    /api/repositories                    - List all repositories
GET    /api/repositories/{id}               - Get repository details
GET    /api/repositories/{id}/commits       - Get repository commits
```

### User Profile Endpoints
```
GET    /api/profile                         - Get user profile
PUT    /api/profile                         - Update user profile
PUT    /api/profile/preferences             - Update preferences
```

---

## 🎨 Frontend Pages & Components

### Pages
1. **Landing Page** (`/`)
   - Hero section with features
   - Demo screenshots
   - Call-to-action buttons

2. **Authentication Pages**
   - `/register` - Sign up form
   - `/login` - Login form

3. **Dashboard** (`/dashboard`)
   - Overview cards (total commits, repos, languages)
   - Contribution heatmap
   - Language usage chart
   - Recent activity timeline

4. **Analytics Pages**
   - `/analytics/contributions` - Detailed contribution analysis
   - `/analytics/languages` - Language breakdown
   - `/analytics/repositories` - Repository statistics

5. **Profile Page** (`/profile`)
   - User information
   - Connected accounts
   - Settings & preferences

### Key Components
```
components/
├── Auth/
│   ├── LoginForm.jsx
│   ├── RegisterForm.jsx
│   └── PrivateRoute.jsx
├── Dashboard/
│   ├── DashboardLayout.jsx
│   ├── StatsCard.jsx
│   ├── ContributionHeatmap.jsx
│   ├── LanguageChart.jsx
│   └── RecentActivity.jsx
├── Analytics/
│   ├── CommitTrendChart.jsx
│   ├── ActiveHoursChart.jsx
│   └── RepositoryList.jsx
├── Profile/
│   ├── ProfileInfo.jsx
│   ├── ConnectedAccounts.jsx
│   └── PreferencesForm.jsx
└── Common/
    ├── Navbar.jsx
    ├── Sidebar.jsx
    ├── LoadingSpinner.jsx
    └── ErrorBoundary.jsx
```

---

## 🚀 Implementation Steps

### Week 1: Backend Foundation
**Day 1-2: Project Setup**
- Initialize Spring Boot project
- Set up PostgreSQL database
- Configure application.properties
- Set up GitHub OAuth application

**Day 3-4: Authentication System**
- Implement user registration/login
- JWT token generation and validation
- Spring Security configuration
- User service and repository layers

**Day 5-7: GitHub Integration**
- GitHub OAuth flow implementation
- GitHub API client service
- Repository sync logic
- Commit data fetching

### Week 2: Frontend Development
**Day 1-2: Project Setup & Auth UI**
- Initialize React project
- Set up routing and state management
- Create login/register pages
- API integration layer

**Day 3-5: Dashboard UI**
- Dashboard layout
- Stats cards components
- Contribution heatmap
- Language usage charts
- Connect to backend APIs

**Day 6-7: Analytics Pages**
- Commit trends visualization
- Repository statistics page
- Active hours analysis
- Profile management UI

### Week 3: Polish & Deploy
**Day 1-2: Testing & Bug Fixes**
- Unit tests for services
- Integration tests for APIs
- Frontend component testing
- Bug fixes and optimizations

**Day 3-4: Documentation**
- README.md with setup instructions
- API documentation
- Architecture diagrams
- User guide

**Day 5-7: Deployment**
- Dockerize applications
- Deploy backend (Railway/Render)
- Deploy frontend (Vercel/Netlify)
- Configure environment variables
- Final testing in production

---

## 📈 Data Flow Architecture

```
User Request
    ↓
React Frontend (UI Layer)
    ↓
Axios HTTP Client
    ↓
Spring Boot REST API (Controller Layer)
    ↓
Service Layer (Business Logic)
    ↓
GitHub API Client ←→ GitHub REST API
    ↓
Repository Layer (Data Access)
    ↓
PostgreSQL Database
```

---

## 🔐 GitHub OAuth Flow

```
1. User clicks "Connect GitHub"
2. Frontend redirects to: /api/github/connect
3. Backend redirects to GitHub OAuth URL
4. User authorizes on GitHub
5. GitHub redirects to: /api/github/callback?code=xxx
6. Backend exchanges code for access_token
7. Backend stores token in database
8. Backend triggers initial sync
9. Redirect user to dashboard
```

---

## 📊 Key GitHub API Endpoints to Use

```
GET /user                              - Get authenticated user
GET /user/repos                        - List user repositories
GET /repos/{owner}/{repo}              - Get repository details
GET /repos/{owner}/{repo}/commits      - List commits
GET /repos/{owner}/{repo}/languages    - Get language statistics
GET /repos/{owner}/{repo}/stats/contributors - Contributor statistics
GET /search/commits                    - Search commits (requires GraphQL for better results)
```

**Rate Limits:**
- Authenticated: 5,000 requests/hour
- Unauthenticated: 60 requests/hour

**Strategy:** Cache aggressively, sync in background jobs

---

## 💡 Pro Tips

1. **GitHub API Rate Limiting**
   - Cache responses for 1 hour minimum
   - Use ETags for conditional requests
   - Implement background sync jobs

2. **Performance Optimization**
   - Index database columns (github_user_id, commit_sha, etc.)
   - Use pagination for large datasets
   - Implement lazy loading on frontend

3. **Security Best Practices**
   - Encrypt GitHub access tokens
   - Use environment variables for secrets
   - Implement CORS properly
   - Add request validation

4. **User Experience**
   - Show loading states during sync
   - Display sync progress
   - Handle API errors gracefully
   - Add empty states for new users

---

## 📝 Future Enhancements

- Multi-platform support (GitLab, Bitbucket)
- Team analytics and collaboration features
- AI-powered coding insights
- Slack/Discord notifications
- Mobile app (React Native)
- Public profile sharing
- Competitive leaderboards

---

## 🎓 Learning Outcomes

By building this project, you'll demonstrate:
- Full-stack development proficiency
- RESTful API design
- OAuth 2.0 implementation
- Database design and optimization
- Data visualization
- External API integration
- State management in React
- JWT authentication
- Docker containerization
- Cloud deployment

---

## 📚 Resources

**Spring Boot:**
- https://spring.io/guides
- https://www.baeldung.com/spring-boot

**GitHub API:**
- https://docs.github.com/en/rest
- https://docs.github.com/en/developers/apps/building-oauth-apps

**React & Charts:**
- https://recharts.org/
- https://react-chartjs-2.js.org/

**OAuth 2.0:**
- https://oauth.net/2/
- https://www.oauth.com/

---

## 🏁 Success Criteria

✅ User can sign up and authenticate  
✅ User can connect GitHub account via OAuth  
✅ System fetches and displays repository data  
✅ Dashboard shows contribution heatmap  
✅ Language statistics are visualized  
✅ Commit trends are displayed over time  
✅ Application is deployed and accessible  
✅ Code is well-documented and on GitHub  

---

**Ready to start coding? Let's begin with setting up the Spring Boot project!** 🚀