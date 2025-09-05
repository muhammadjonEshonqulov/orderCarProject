# OrderCar Management System

A comprehensive car dealership management system built with Spring Boot backend and Vue.js frontend.

## 🚀 Features

- **Car Management**: Add, edit, delete cars with detailed specifications
- **Car Model Management**: Manage car models and categories
- **Order Management**: Process customer orders and track status
- **User Management**: Role-based access control (Admin, Manager, Operator, User)
- **Dashboard**: Real-time statistics and analytics
- **Authentication**: JWT-based secure authentication
- **Responsive Design**: Modern UI with Tailwind CSS

## 🏗️ Architecture

- **Backend**: Spring Boot 3.2.0 with Java 17
- **Frontend**: Vue.js 3 with TypeScript
- **Database**: PostgreSQL
- **Authentication**: JWT tokens
- **UI Framework**: Tailwind CSS
- **State Management**: Pinia
- **Build Tool**: Vite

## 🐳 Docker Deployment (Recommended)

### Quick Start with Docker

```bash
# Clone the repository
git clone <repository-url>
cd orderCar

# Quick setup
make setup

# Or manual setup
cp docker/env.example .env
docker-compose up --build -d
```

### Access the Application
- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080/api
- **API Documentation**: http://localhost:8080/api/swagger-ui.html

### Docker Commands
```bash
# Start all services
make up

# View logs
make logs

# Check health
make health

# Stop services
make down

# Database backup
make db-backup
```

For detailed Docker instructions, see [docker/README.md](docker/README.md)

## 🛠️ Manual Development Setup

### Prerequisites
- Java 17+
- Node.js 18+
- PostgreSQL 15+
- Maven 3.9+

### Backend Setup

```bash
# Navigate to project root
cd orderCar

# Install dependencies
mvn clean install

# Configure database
# Update src/main/resources/application.yml with your database credentials

# Run the application
mvn spring-boot:run
```

### Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

### Database Setup

```sql
-- Create database
CREATE DATABASE ordercar_db;

-- Create user (optional)
CREATE USER ordercar_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE ordercar_db TO ordercar_user;
```

## 📊 Default Credentials

### Admin User
- **Username**: admin
- **Password**: admin123
- **Role**: ADMIN

### Manager User
- **Username**: manager
- **Password**: manager123
- **Role**: MANAGER

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Spring profile | `dev` |
| `DB_HOST` | Database host | `localhost` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `ordercar_db` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | JWT secret key | `default-secret` |
| `JWT_EXPIRATION` | JWT expiration (ms) | `86400000` |

### API Endpoints

#### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

#### Cars
- `GET /api/cars` - Get all cars
- `POST /api/cars` - Create new car
- `PUT /api/cars/{id}` - Update car
- `DELETE /api/cars/{id}` - Delete car

#### Car Models
- `GET /api/car-models` - Get all car models
- `POST /api/car-models` - Create new car model
- `PUT /api/car-models/{id}` - Update car model
- `DELETE /api/car-models/{id}` - Delete car model

#### Orders
- `GET /api/orders` - Get all orders
- `POST /api/orders` - Create new order
- `PUT /api/orders/{id}/status` - Update order status
- `DELETE /api/orders/{id}` - Delete order

#### Users
- `GET /api/users` - Get all users
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

## 🧪 Testing

### Backend Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=OrderControllerTest
```

### Frontend Tests
```bash
# Navigate to frontend
cd frontend

# Run tests
npm run test
```

## 📈 Monitoring

### Health Checks
- **Backend**: http://localhost:8080/actuator/health
- **Frontend**: http://localhost/health

### Metrics
- **Backend**: http://localhost:8080/actuator/metrics
- **Application Info**: http://localhost:8080/actuator/info

## 🔒 Security

- JWT-based authentication
- Role-based access control
- Password encryption
- CORS configuration
- Input validation
- SQL injection prevention

## 📝 API Documentation

Interactive API documentation is available at:
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v3/api-docs

## 🚀 Deployment

### Docker (Recommended)
See [docker/README.md](docker/README.md) for detailed Docker deployment instructions.

### Manual Deployment

#### Backend
```bash
# Build JAR
mvn clean package

# Run JAR
java -jar target/order-car-management-1.0.0.jar
```

#### Frontend
```bash
# Build for production
npm run build

# Serve with nginx or any web server
# Copy dist/ contents to web server directory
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

For support and questions:
- Create an issue in the repository
- Check the documentation in `docker/README.md`
- Review the API documentation at `/api/swagger-ui.html`

## 🔄 Changelog

### Version 1.0.0
- Initial release
- Complete CRUD operations for all entities
- JWT authentication
- Role-based access control
- Responsive UI
- Docker support
- API documentation
