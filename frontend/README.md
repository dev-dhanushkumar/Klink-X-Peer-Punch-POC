# DevMetrics Frontend

This is the frontend application for DevMetrics, built with React 18 and Tailwind CSS.

## 🚀 Quick Start

### Prerequisites

- Node.js 18+ and npm
- Backend API running on `http://localhost:8080`

### Installation

1. **Navigate to frontend directory:**

```bash
cd frontend
```

2. **Install dependencies:**

```bash
npm install
```

3. **Configure environment:**

```bash
cp .env.example .env
```

Edit `.env` with your configuration.

4. **Start development server:**

```bash
npm start
```

Frontend will run on `http://localhost:3000`

## 📁 Project Structure

```
frontend/
├── public/
│   ├── index.html
│   └── manifest.json
├── src/
│   ├── components/         # Reusable components
│   │   ├── auth/
│   │   ├── common/
│   │   ├── dashboard/
│   │   └── layout/
│   ├── pages/             # Page components
│   │   ├── Landing.jsx
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   ├── Dashboard.jsx
│   │   ├── Analytics.jsx
│   │   └── Profile.jsx
│   ├── services/          # API services
│   │   ├── api.js
│   │   └── authService.js
│   ├── context/           # React Context
│   │   ├── AuthContext.jsx
│   │   └── ThemeContext.jsx
│   ├── hooks/             # Custom hooks
│   ├── utils/             # Utility functions
│   ├── constants/         # Constants
│   ├── App.jsx
│   ├── index.js
│   └── index.css
├── package.json
├── tailwind.config.js
├── postcss.config.js
├── Dockerfile
├── .env.example
└── README.md
```

## 🎨 Technology Stack

- **React 18** - UI framework
- **React Router v6** - Routing
- **Tailwind CSS** - Styling
- **Axios** - HTTP client
- **Recharts** - Charts and visualizations
- **React Hot Toast** - Notifications
- **Headless UI** - Accessible components
- **Heroicons** - Icons

## 🛠️ Available Scripts

### Development

```bash
npm start          # Start development server
npm run build      # Build for production
npm test           # Run tests
```

### Code Quality

```bash
npm run lint       # Run ESLint
npm run lint:fix   # Fix ESLint errors
npm run format     # Format code with Prettier
npm run format:check # Check code formatting
```

## 🎨 Tailwind CSS

### Custom Configuration

The project uses a custom Tailwind configuration with:

- Custom color palette (primary, secondary)
- Extended font family (Inter, Fira Code)
- Custom shadows and utilities
- Dark mode support

### Custom Components

Predefined component classes:

```css
.btn              /* Base button */
.btn-primary      /* Primary button */
.btn-secondary    /* Secondary button */
.btn-outline      /* Outline button */
.card             /* Card container */
.card-hover       /* Card with hover effect */
.input            /* Form input */
.label            /* Form label */
```

## 🌐 API Integration

### Configuration

Configure API URL in `.env`:

```properties
REACT_APP_API_URL=http://localhost:8080/api
```

### API Service

The `api.js` service provides:

- Axios instance with base configuration
- Request interceptor (adds auth token)
- Response interceptor (handles 401 errors)

### Using API Services

```javascript
import { authService } from './services/authService';

// Login
const response = await authService.login(email, password);

// Get current user
const user = await authService.getCurrentUser();
```

## 🔐 Authentication

The app uses JWT-based authentication with:

- `AuthContext` for global auth state
- `PrivateRoute` component for protected routes
- Automatic token injection in API requests
- Auto-redirect on token expiration

## 🎨 Theming

Theme support with:

- `ThemeContext` for theme management
- Light/dark mode toggle
- System preference detection
- Persistent theme preference

## 🧪 Testing

### Run Tests

```bash
npm test
```

### Test Coverage

```bash
npm test -- --coverage
```

## 🐳 Docker

### Build Docker Image

```bash
docker build -t devmetrics-frontend .
```

### Run Container

```bash
docker run -p 3000:80 devmetrics-frontend
```

## 📦 Building for Production

### Create Production Build

```bash
npm run build
```

Build files will be in the `build/` directory.

### Environment Variables

Set production environment variables:

```properties
REACT_APP_API_URL=https://api.devmetrics.com/api
```

## 🚀 Deployment

### Vercel

```bash
# Install Vercel CLI
npm i -g vercel

# Deploy
vercel --prod
```

### Netlify

```bash
# Install Netlify CLI
npm i -g netlify-cli

# Deploy
netlify deploy --prod
```

## 📝 Code Style

The project follows:

- ESLint with React rules
- Prettier for code formatting
- Airbnb JavaScript style guide

## 🎯 Project Status

This is the **initial setup** with:

✅ Project structure  
✅ Tailwind CSS configuration  
✅ Routing setup  
✅ Auth context  
✅ Theme context  
✅ API service layer  
✅ Basic pages (placeholders)

### Next Steps

- Implement authentication forms
- Build dashboard components
- Create analytics visualizations
- Add GitHub integration UI
- Implement profile management

## 🤝 Contributing

1. Create a feature branch
2. Make your changes
3. Run linting and tests
4. Submit a pull request

## 📄 License

MIT License - see LICENSE file for details

## 🆘 Troubleshooting

### Port 3000 in use

```bash
# Find and kill process
lsof -i :3000
kill -9 <PID>
```

### Module not found errors

```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Tailwind styles not working

Ensure `tailwind.config.js` content paths are correct and restart dev server.

## 📞 Support

For issues:
- Check the documentation
- Review console errors
- Open an issue on GitHub
