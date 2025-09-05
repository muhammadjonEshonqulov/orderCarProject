# OrderCar Management System - Frontend

A modern, responsive Vue.js frontend application for the OrderCar Management System. This application provides a beautiful and intuitive interface for managing car inventory, orders, and users.

## 🚀 Features

- **Modern UI/UX**: Clean, responsive design with Tailwind CSS
- **Authentication**: JWT-based authentication with role-based access control
- **Car Management**: Complete CRUD operations for car inventory
- **Model Management**: Manage car models and categories
- **Order Management**: Create and track customer orders
- **User Management**: Admin panel for user management
- **Real-time Updates**: Reactive data with Pinia state management
- **Responsive Design**: Mobile-first approach with responsive layouts
- **Type Safety**: Full TypeScript support
- **Error Handling**: Comprehensive error handling and user feedback

## 🛠️ Tech Stack

- **Vue 3** - Progressive JavaScript framework
- **TypeScript** - Type-safe JavaScript
- **Vite** - Fast build tool and dev server
- **Pinia** - State management
- **Vue Router** - Client-side routing
- **Tailwind CSS** - Utility-first CSS framework
- **Axios** - HTTP client
- **Vue Toastification** - Toast notifications
- **Lucide Vue** - Beautiful icons
- **Headless UI** - Accessible UI components

## 📋 Prerequisites

- Node.js 18+ 
- npm or yarn
- Backend API running on `http://localhost:8080`

## 🚀 Getting Started

### Installation

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

### Development

Start the development server:
```bash
npm run dev
```

The application will be available at `http://localhost:3000`

### Building for Production

Build the application for production:
```bash
npm run build
```

Preview the production build:
```bash
npm run preview
```

## 📁 Project Structure

```
frontend/
├── src/
│   ├── assets/
│   │   └── styles/
│   │       └── main.css          # Global styles
│   ├── components/
│   │   ├── ui/                   # Reusable UI components
│   │   │   ├── Button.vue
│   │   │   ├── Card.vue
│   │   │   ├── DataTable.vue
│   │   │   ├── Input.vue
│   │   │   └── Select.vue
│   │   └── Layout.vue            # Main layout component
│   ├── pages/                    # Page components
│   │   ├── DashboardPage.vue
│   │   ├── LoginPage.vue
│   │   ├── CarsPage.vue
│   │   ├── CarModelsPage.vue
│   │   ├── OrdersPage.vue
│   │   ├── UsersPage.vue
│   │   └── NotFoundPage.vue
│   ├── services/
│   │   └── api.ts               # API service layer
│   ├── stores/                  # Pinia stores
│   │   ├── auth.ts
│   │   ├── cars.ts
│   │   ├── carModels.ts
│   │   ├── orders.ts
│   │   └── users.ts
│   ├── types/
│   │   └── index.ts             # TypeScript type definitions
│   ├── App.vue                  # Root component
│   └── main.ts                  # Application entry point
├── index.html
├── package.json
├── tailwind.config.js
├── tsconfig.json
└── vite.config.ts
```

## 🔐 Authentication & Authorization

The application implements role-based access control with the following roles:

- **ADMIN**: Full access to all features
- **MANAGER**: Can manage cars, models, and orders
- **OPERATOR**: Can update order statuses
- **USER**: Basic access for viewing and creating orders

## 📱 Pages Overview

### Dashboard
- Welcome section with user information
- Statistics cards showing system overview
- Recent orders and available cars
- Quick action buttons

### Cars Management
- View all cars with filtering options
- Create, edit, and delete cars (Manager+)
- Update car status (Manager+)
- Search by model, color, status, and year

### Car Models Management
- Manage car model catalog
- Create, edit, and delete models (Manager+)
- Toggle model status (Manager+)
- Filter by category and status

### Orders Management
- View all orders with filtering
- Create new orders
- Update order status (Operator+)
- Delete orders (Manager+)
- Search by status, model, and date range

### Users Management (Admin Only)
- Manage system users
- Create, edit, and delete users
- Toggle user status
- Filter by role

## 🎨 UI Components

The application includes a comprehensive set of reusable UI components:

- **Button**: Various styles and sizes with loading states
- **Input**: Form inputs with validation and error states
- **Select**: Dropdown selects with options
- **Card**: Container component for content sections
- **DataTable**: Advanced table with sorting, filtering, and actions
- **Layout**: Main application layout with navigation

## 🔧 Configuration

### API Configuration
The API base URL is configured in `vite.config.ts`:
```typescript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    secure: false,
  },
}
```

### Environment Variables
Create a `.env` file for environment-specific configuration:
```env
VITE_API_BASE_URL=http://localhost:8080
VITE_APP_TITLE=OrderCar Management System
```

## 🚀 Deployment

### Build for Production
```bash
npm run build
```

### Deploy to Static Hosting
The built files in the `dist` directory can be deployed to any static hosting service like:
- Vercel
- Netlify
- GitHub Pages
- AWS S3 + CloudFront

### Docker Deployment
Create a `Dockerfile`:
```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

## 🧪 Testing

Run linting:
```bash
npm run lint
```

Type checking:
```bash
npm run type-check
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions, please contact the development team or create an issue in the repository.

---

**OrderCar Management System Frontend** - Built with ❤️ using Vue.js
