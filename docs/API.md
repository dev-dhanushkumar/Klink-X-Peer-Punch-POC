# DevMetrics - API Documentation

Base URL: `http://localhost:8080/api`

## 📋 Table of Contents

- [Authentication](#authentication)
- [GitHub Integration](#github-integration)
- [Analytics](#analytics)
- [Repositories](#repositories)
- [User Profile](#user-profile)
- [Error Handling](#error-handling)

---

## Authentication

### Register User

**Endpoint:** `POST /api/auth/register`

**Description:** Create a new user account.

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "createdAt": "2025-12-07T10:30:00Z"
}
```

---

### Login

**Endpoint:** `POST /api/auth/login`

**Description:** Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com"
  }
}
```

---

### Get Current User

**Endpoint:** `GET /api/auth/me`

**Description:** Get authenticated user details.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "createdAt": "2025-12-07T10:30:00Z",
  "githubConnected": true
}
```

---

### Logout

**Endpoint:** `POST /api/auth/logout`

**Description:** Invalidate current session.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "message": "Successfully logged out"
}
```

---

### Refresh Token

**Endpoint:** `POST /api/auth/refresh-token`

**Description:** Refresh JWT token.

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 86400
}
```

---

## GitHub Integration

### Connect GitHub Account

**Endpoint:** `GET /api/github/connect`

**Description:** Initiate GitHub OAuth flow.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `302 Redirect`
Redirects to GitHub OAuth authorization page.

---

### OAuth Callback

**Endpoint:** `GET /api/github/callback`

**Description:** Handle GitHub OAuth callback.

**Query Parameters:**
- `code` - Authorization code from GitHub
- `state` - CSRF protection token

**Response:** `302 Redirect`
Redirects to frontend dashboard with success/error status.

---

### Disconnect GitHub

**Endpoint:** `POST /api/github/disconnect`

**Description:** Remove GitHub account connection.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "message": "GitHub account disconnected successfully"
}
```

---

### Check Connection Status

**Endpoint:** `GET /api/github/status`

**Description:** Check if GitHub account is connected.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "connected": true,
  "githubUsername": "johndoe",
  "lastSynced": "2025-12-07T12:00:00Z"
}
```

---

### Trigger Manual Sync

**Endpoint:** `POST /api/github/sync`

**Description:** Manually trigger GitHub data synchronization.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `202 Accepted`
```json
{
  "message": "Sync initiated",
  "syncId": "sync-12345",
  "estimatedDuration": "2-5 minutes"
}
```

---

## Analytics

### Dashboard Overview

**Endpoint:** `GET /api/analytics/overview`

**Description:** Get summary statistics for dashboard.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "totalCommits": 1247,
  "totalRepositories": 23,
  "topLanguages": ["JavaScript", "Java", "Python"],
  "currentStreak": 15,
  "longestStreak": 42,
  "thisWeekCommits": 28,
  "lastSyncedAt": "2025-12-07T12:00:00Z"
}
```

---

### Contribution Heatmap

**Endpoint:** `GET /api/analytics/contributions`

**Description:** Get contribution data for heatmap visualization.

**Headers:**
```
Authorization: Bearer {token}
```

**Query Parameters:**
- `startDate` - Start date (ISO 8601) - optional, defaults to 1 year ago
- `endDate` - End date (ISO 8601) - optional, defaults to today

**Response:** `200 OK`
```json
{
  "data": [
    {
      "date": "2025-01-01",
      "count": 5,
      "level": 2
    },
    {
      "date": "2025-01-02",
      "count": 12,
      "level": 4
    }
  ],
  "totalContributions": 847,
  "dateRange": {
    "start": "2024-12-07",
    "end": "2025-12-07"
  }
}
```

---

### Language Statistics

**Endpoint:** `GET /api/analytics/languages`

**Description:** Get programming language usage statistics.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "languages": [
    {
      "name": "JavaScript",
      "bytes": 2547890,
      "percentage": 42.5,
      "color": "#f1e05a"
    },
    {
      "name": "Java",
      "bytes": 1823456,
      "percentage": 30.4,
      "color": "#b07219"
    },
    {
      "name": "Python",
      "bytes": 987234,
      "percentage": 16.5,
      "color": "#3572A5"
    }
  ],
  "totalBytes": 5987654,
  "calculatedAt": "2025-12-07T12:00:00Z"
}
```

---

### Commit Trends

**Endpoint:** `GET /api/analytics/commit-trends`

**Description:** Get commit frequency over time.

**Headers:**
```
Authorization: Bearer {token}
```

**Query Parameters:**
- `period` - Time period: `30d`, `90d`, `365d` (default: `30d`)
- `groupBy` - Group by: `day`, `week`, `month` (default: `day`)

**Response:** `200 OK`
```json
{
  "period": "30d",
  "groupBy": "day",
  "data": [
    {
      "date": "2025-11-07",
      "commits": 8,
      "additions": 234,
      "deletions": 89
    },
    {
      "date": "2025-11-08",
      "commits": 5,
      "additions": 156,
      "deletions": 42
    }
  ],
  "summary": {
    "totalCommits": 247,
    "totalAdditions": 5678,
    "totalDeletions": 2341,
    "averageCommitsPerDay": 8.2
  }
}
```

---

### Repository Statistics

**Endpoint:** `GET /api/analytics/repositories`

**Description:** Get statistics for all repositories.

**Headers:**
```
Authorization: Bearer {token}
```

**Query Parameters:**
- `sort` - Sort by: `commits`, `stars`, `updated` (default: `commits`)
- `limit` - Limit results (default: 10, max: 50)

**Response:** `200 OK`
```json
{
  "repositories": [
    {
      "id": 1,
      "name": "awesome-project",
      "fullName": "johndoe/awesome-project",
      "description": "An awesome project",
      "language": "JavaScript",
      "stars": 234,
      "forks": 45,
      "commits": 187,
      "lastCommitAt": "2025-12-07T10:00:00Z",
      "isPrivate": false
    }
  ],
  "total": 23
}
```

---

### Active Coding Hours

**Endpoint:** `GET /api/analytics/active-hours`

**Description:** Get most active coding hours analysis.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "hourlyDistribution": [
    { "hour": 0, "commits": 12 },
    { "hour": 1, "commits": 5 },
    { "hour": 9, "commits": 45 },
    { "hour": 10, "commits": 78 }
  ],
  "peakHours": [9, 10, 14, 15],
  "mostActiveHour": 10,
  "leastActiveHour": 3
}
```

---

### Commit Streak

**Endpoint:** `GET /api/analytics/streak`

**Description:** Get current and longest commit streak.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "currentStreak": 15,
  "longestStreak": 42,
  "streakStart": "2025-11-23",
  "streakEnd": "2025-12-07",
  "longestStreakStart": "2025-05-10",
  "longestStreakEnd": "2025-06-21"
}
```

---

## Repositories

### List Repositories

**Endpoint:** `GET /api/repositories`

**Description:** Get all user repositories.

**Headers:**
```
Authorization: Bearer {token}
```

**Query Parameters:**
- `page` - Page number (default: 0)
- `size` - Page size (default: 20, max: 100)
- `sort` - Sort field (default: `updatedAt`)
- `order` - Sort order: `asc`, `desc` (default: `desc`)

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "name": "devmetrics",
      "fullName": "johndoe/devmetrics",
      "description": "Developer analytics platform",
      "language": "Java",
      "stars": 10,
      "forks": 2,
      "isPrivate": false,
      "createdAt": "2025-01-15T10:00:00Z",
      "updatedAt": "2025-12-07T12:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 23,
  "totalPages": 2
}
```

---

### Get Repository Details

**Endpoint:** `GET /api/repositories/{id}`

**Description:** Get detailed information about a specific repository.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "devmetrics",
  "fullName": "johndoe/devmetrics",
  "description": "Developer analytics platform",
  "language": "Java",
  "stars": 10,
  "forks": 2,
  "isPrivate": false,
  "url": "https://github.com/johndoe/devmetrics",
  "createdAt": "2025-01-15T10:00:00Z",
  "updatedAt": "2025-12-07T12:00:00Z",
  "lastCommitAt": "2025-12-07T10:00:00Z",
  "totalCommits": 187,
  "contributors": 3
}
```

---

### Get Repository Commits

**Endpoint:** `GET /api/repositories/{id}/commits`

**Description:** Get commits for a specific repository.

**Headers:**
```
Authorization: Bearer {token}
```

**Query Parameters:**
- `page` - Page number (default: 0)
- `size` - Page size (default: 20, max: 100)
- `since` - Start date (ISO 8601) - optional
- `until` - End date (ISO 8601) - optional

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "sha": "a1b2c3d4e5f6",
      "message": "Add user authentication",
      "authorName": "John Doe",
      "authorEmail": "john@example.com",
      "committedAt": "2025-12-07T10:00:00Z",
      "additions": 234,
      "deletions": 45,
      "totalChanges": 279
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 187,
  "totalPages": 10
}
```

---

## User Profile

### Get User Profile

**Endpoint:** `GET /api/profile`

**Description:** Get user profile information.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "createdAt": "2025-12-07T10:30:00Z",
  "githubAccount": {
    "username": "johndoe",
    "userId": 12345678,
    "connectedAt": "2025-12-07T11:00:00Z",
    "lastSyncedAt": "2025-12-07T12:00:00Z"
  },
  "preferences": {
    "theme": "dark",
    "emailNotifications": true,
    "publicProfile": false
  }
}
```

---

### Update User Profile

**Endpoint:** `PUT /api/profile`

**Description:** Update user profile information.

**Headers:**
```
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "username": "john_doe_updated",
  "email": "john.new@example.com"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "username": "john_doe_updated",
  "email": "john.new@example.com",
  "updatedAt": "2025-12-07T13:00:00Z"
}
```

---

### Update Preferences

**Endpoint:** `PUT /api/profile/preferences`

**Description:** Update user preferences.

**Headers:**
```
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "theme": "light",
  "emailNotifications": false,
  "publicProfile": true
}
```

**Response:** `200 OK`
```json
{
  "theme": "light",
  "emailNotifications": false,
  "publicProfile": true,
  "updatedAt": "2025-12-07T13:00:00Z"
}
```

---

## Error Handling

All endpoints follow standard HTTP status codes and return errors in the following format:

### Error Response Format

```json
{
  "timestamp": "2025-12-07T13:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for request",
  "errors": [
    {
      "field": "email",
      "message": "Email is required"
    }
  ],
  "path": "/api/auth/register"
}
```

### Common Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `202 Accepted` - Request accepted for processing
- `204 No Content` - Successful deletion
- `400 Bad Request` - Invalid request parameters
- `401 Unauthorized` - Authentication required or failed
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource conflict (e.g., duplicate email)
- `429 Too Many Requests` - Rate limit exceeded
- `500 Internal Server Error` - Server error
- `503 Service Unavailable` - Service temporarily unavailable

### Rate Limiting

API requests are rate limited:
- **Authenticated users:** 1000 requests/hour
- **GitHub sync operations:** 10 requests/hour

Rate limit headers are included in responses:
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1638889200
```

---

## API Versioning

The API version is included in the base URL. Current version: `v1`

Future versions will be accessible via:
- `http://localhost:8080/api/v2/...`

---

## Authentication

All protected endpoints require a JWT token in the Authorization header:

```
Authorization: Bearer {your-jwt-token}
```

Tokens expire after 24 hours by default. Use the refresh token endpoint to obtain a new token.

---

For more information, visit the interactive API documentation at:
`http://localhost:8080/swagger-ui.html`
