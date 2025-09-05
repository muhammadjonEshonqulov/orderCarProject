# OrderCar Frontend - Installation Guide

## Quick Start

1. **Navigate to the frontend directory:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start the development server:**
   ```bash
   npm run dev
   ```

4. **Open your browser:**
   Navigate to `http://localhost:3000`

## Default Login Credentials

The application expects the backend to be running with default users. Common test credentials might be:

- **Admin**: `admin` / `admin123`
- **Manager**: `manager` / `manager123`
- **Operator**: `operator` / `operator123`
- **User**: `user` / `user123`

*Note: These are example credentials. Check your backend data.sql file for actual default users.*

## Features Overview

✅ **Complete CRUD Operations**
- Cars management with filtering and search
- Car models management with categories
- Orders management with status tracking
- Users management (Admin only)

✅ **Authentication & Authorization**
- JWT-based authentication
- Role-based access control
- Protected routes
- Automatic token refresh

✅ **Modern UI/UX**
- Responsive design (mobile-first)
- Beautiful Tailwind CSS styling
- Interactive components
- Toast notifications
- Loading states

✅ **Developer Experience**
- TypeScript for type safety
- Pinia for state management
- Vue 3 Composition API
- Hot module replacement
- ESLint configuration

## Project Structure

```
frontend/
├── src/
│   ├── components/ui/     # Reusable UI components
│   ├── pages/            # Page components
│   ├── stores/           # Pinia stores
│   ├── services/         # API services
│   ├── types/            # TypeScript definitions
│   └── assets/styles/    # Global styles
├── package.json
├── vite.config.ts
├── tailwind.config.js
└── README.md
```

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint
- `npm run type-check` - Run TypeScript checks

## Backend Requirements

Make sure your Spring Boot backend is running on `http://localhost:8080` with:
- CORS enabled for `http://localhost:3000`
- JWT authentication configured
- All API endpoints available

## Troubleshooting

1. **CORS Issues**: Ensure backend CORS is configured for `http://localhost:3000`
2. **API Connection**: Verify backend is running on port 8080
3. **Authentication**: Check JWT secret and expiration settings
4. **Build Issues**: Clear node_modules and reinstall dependencies

## Production Deployment

1. Build the application:
   ```bash
   npm run build
   ```

2. Deploy the `dist` folder to your hosting service

3. Configure your web server to serve the Vue app for all routes (SPA routing)

---

**Ready to go!** 🚀 Your Vue.js frontend is now complete and ready to work with your Spring Boot backend.
