# Enabling GitHub Actions CI/CD

The GitHub Actions workflows are currently **disabled** and will only run manually. This prevents failures and wasted Actions minutes while you set up the project.

## Current Status

✅ **Safe to push to GitHub** - No automatic workflows will run  
⚠️ **Manual trigger only** - You can run workflows from the Actions tab when ready

## Before Enabling Automatic CI/CD

### 1. Backend Prerequisites

Set up these GitHub repository secrets (Settings → Secrets and variables → Actions):

```bash
# Database Configuration
DB_HOST=your-db-host
DB_PORT=5432
DB_NAME=devmetrics
DB_USERNAME=your-username
DB_PASSWORD=your-password

# JWT Configuration
JWT_SECRET=your-256-bit-secret-key

# GitHub OAuth (optional for CI, but needed for production)
GITHUB_CLIENT_ID=your-client-id
GITHUB_CLIENT_SECRET=your-client-secret

# Redis (optional)
REDIS_HOST=localhost
REDIS_PORT=6379

# Application
CORS_ALLOWED_ORIGINS=http://localhost:3000
```

### 2. Frontend Prerequisites

Set up these GitHub repository secrets:

```bash
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_GITHUB_CLIENT_ID=your-client-id
```

### 3. Test Locally First

Before enabling automatic workflows:

```bash
# Backend - Make sure this works
cd backend
./mvnw clean install

# Frontend - Make sure this works
cd frontend
npm install
npm run build
```

## Enabling Automatic Workflows

Once you've completed the prerequisites:

### Option 1: Edit workflow files

1. Open `.github/workflows/backend.yml` and `.github/workflows/frontend.yml`
2. Uncomment the `push:` and `pull_request:` sections
3. Remove or comment out `workflow_dispatch:`
4. Commit and push

### Option 2: Keep manual trigger + auto trigger

You can have both! Just uncomment the push/pull_request sections without removing workflow_dispatch.

## Running Workflows Manually (Current Setup)

1. Go to your GitHub repository
2. Click **Actions** tab
3. Select **Backend CI/CD** or **Frontend CI/CD**
4. Click **Run workflow** button
5. Select the branch and click **Run workflow**

This lets you test the CI/CD pipeline without it running on every push.

## Cost Considerations

- **Public repos**: Unlimited GitHub Actions minutes
- **Private repos**: 2,000 free minutes/month, then $0.008/minute
- **Current setup**: No automatic runs = no unexpected costs
- **When enabled**: Each push triggers workflow (~2-5 minutes each)

## Recommendations

1. ✅ Keep workflows disabled initially
2. ✅ Set up all secrets in GitHub repository settings
3. ✅ Test builds locally first
4. ✅ Run workflows manually to verify they work
5. ✅ Only then enable automatic triggers
6. ✅ Consider enabling only on `main` branch initially

## Need Help?

- See `Docs/SETUP.md` for complete setup instructions
- GitHub Actions syntax: https://docs.github.com/actions
- Secret management: https://docs.github.com/actions/security-guides/encrypted-secrets
