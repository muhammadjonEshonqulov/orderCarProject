# OrderCar Management System - Docker Setup

This document provides comprehensive instructions for running the OrderCar Management System using Docker.

## 🐳 Docker Architecture

The system consists of the following services:
- **PostgreSQL Database** - Data persistence
- **Spring Boot Backend** - REST API server
- **Vue.js Frontend** - Web application (served by Nginx)
- **Redis** - Caching and session storage

## 📋 Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+
- At least 4GB RAM available
- Ports 80, 8080, 5432, 6379 available

## 🚀 Quick Start

### 1. Clone and Setup
```bash
git clone <repository-url>
cd orderCar
```

### 2. Environment Configuration
```bash
# Copy environment template
cp docker/env.example .env

# Edit environment variables (optional)
nano .env
```

### 3. Build and Run
```bash
# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up --build -d
```

### 4. Access the Application
- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080/api
- **API Documentation**: http://localhost:8080/api/swagger-ui.html

## 🔧 Service Details

### PostgreSQL Database
- **Port**: 5432
- **Database**: ordercar_db
- **Username**: postgres
- **Password**: postgres
- **Persistent Volume**: postgres_data

### Spring Boot Backend
- **Port**: 8080
- **Health Check**: http://localhost:8080/actuator/health
- **Profile**: prod
- **JAR Location**: target/order-car-management-1.0.0.jar

### Vue.js Frontend
- **Port**: 80
- **Served by**: Nginx
- **Build Command**: npm run build
- **Static Files**: /usr/share/nginx/html

### Redis Cache
- **Port**: 6379
- **Persistent Volume**: redis_data
- **Health Check**: redis-cli ping

## 🛠️ Development Commands

### Build Individual Services
```bash
# Build backend only
docker build -f Dockerfile.backend -t ordercar-backend .

# Build frontend only
docker build -f Dockerfile.frontend -t ordercar-frontend .
```

### Run Specific Services
```bash
# Start only database
docker-compose up postgres

# Start backend and database
docker-compose up postgres backend

# Start frontend and backend
docker-compose up frontend backend
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres
```

### Database Operations
```bash
# Connect to database
docker-compose exec postgres psql -U postgres -d ordercar_db

# Backup database
docker-compose exec postgres pg_dump -U postgres ordercar_db > backup.sql

# Restore database
docker-compose exec -T postgres psql -U postgres ordercar_db < backup.sql
```

## 🔍 Health Checks

All services include health checks:

```bash
# Check service status
docker-compose ps

# Manual health checks
curl http://localhost:8080/actuator/health  # Backend
curl http://localhost/health                # Frontend
docker-compose exec redis redis-cli ping    # Redis
```

## 📊 Monitoring

### Service Status
```bash
# View running containers
docker-compose ps

# View resource usage
docker stats
```

### Logs
```bash
# Real-time logs
docker-compose logs -f

# Logs with timestamps
docker-compose logs -f -t
```

## 🗂️ Data Persistence

### Volumes
- `postgres_data`: Database files
- `redis_data`: Redis persistence

### Backup Strategy
```bash
# Create backup script
cat > backup.sh << 'EOF'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
docker-compose exec -T postgres pg_dump -U postgres ordercar_db > "backup_${DATE}.sql"
echo "Backup created: backup_${DATE}.sql"
EOF

chmod +x backup.sh
./backup.sh
```

## 🔒 Security Considerations

### Environment Variables
- Change default passwords in production
- Use strong JWT secrets
- Rotate secrets regularly

### Network Security
- Services communicate via internal Docker network
- Only necessary ports exposed to host
- Nginx handles SSL termination (configure separately)

## 🚨 Troubleshooting

### Common Issues

1. **Port Conflicts**
   ```bash
   # Check port usage
   netstat -tulpn | grep :80
   netstat -tulpn | grep :8080
   ```

2. **Database Connection Issues**
   ```bash
   # Check database logs
   docker-compose logs postgres
   
   # Test connection
   docker-compose exec backend curl http://localhost:8080/actuator/health
   ```

3. **Frontend Build Issues**
   ```bash
   # Rebuild frontend
   docker-compose build --no-cache frontend
   ```

4. **Memory Issues**
   ```bash
   # Check Docker memory usage
   docker system df
   docker system prune -f
   ```

### Reset Everything
```bash
# Stop and remove all containers, networks, volumes
docker-compose down -v

# Remove all images
docker-compose down --rmi all

# Start fresh
docker-compose up --build
```

## 📈 Production Deployment

### Environment Setup
1. Copy `docker/env.example` to `.env`
2. Update all passwords and secrets
3. Configure SSL certificates for Nginx
4. Set up proper logging and monitoring

### Scaling
```bash
# Scale backend instances
docker-compose up --scale backend=3

# Use load balancer (configure separately)
```

### Updates
```bash
# Update application
git pull
docker-compose build
docker-compose up -d

# Zero-downtime deployment (with load balancer)
```

## 📝 Additional Notes

- All services restart automatically unless stopped
- Health checks ensure service reliability
- Logs are available via Docker Compose
- Data persists between container restarts
- Network isolation provides security

For more information, refer to the main project README.md
