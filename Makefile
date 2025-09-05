# OrderCar Management System - Docker Makefile

.PHONY: help build up down restart logs clean backup restore

# Default target
help: ## Show this help message
	@echo "OrderCar Management System - Docker Commands"
	@echo "============================================="
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}' $(MAKEFILE_LIST)

# Build and run
build: ## Build all Docker images
	docker-compose build

up: ## Start all services
	docker-compose up -d

up-build: ## Build and start all services
	docker-compose up --build -d

dev: ## Start services in development mode (with logs)
	docker-compose up --build

# Stop and cleanup
down: ## Stop all services
	docker-compose down

restart: ## Restart all services
	docker-compose restart

clean: ## Stop services and remove volumes
	docker-compose down -v

clean-all: ## Stop services, remove volumes and images
	docker-compose down -v --rmi all

# Logs and monitoring
logs: ## Show logs for all services
	docker-compose logs -f

logs-backend: ## Show backend logs
	docker-compose logs -f backend

logs-frontend: ## Show frontend logs
	docker-compose logs -f frontend

logs-db: ## Show database logs
	docker-compose logs -f postgres

status: ## Show service status
	docker-compose ps

# Database operations
db-connect: ## Connect to PostgreSQL database
	docker-compose exec postgres psql -U postgres -d ordercar_db

db-backup: ## Backup database
	@mkdir -p backups
	docker-compose exec -T postgres pg_dump -U postgres ordercar_db > backups/backup_$$(date +%Y%m%d_%H%M%S).sql
	@echo "Database backup created in backups/ directory"

db-restore: ## Restore database from backup (usage: make db-restore FILE=backup.sql)
	@if [ -z "$(FILE)" ]; then echo "Usage: make db-restore FILE=backup.sql"; exit 1; fi
	docker-compose exec -T postgres psql -U postgres ordercar_db < $(FILE)

# Individual services
backend: ## Start only backend and database
	docker-compose up -d postgres backend

frontend: ## Start only frontend
	docker-compose up -d frontend

db: ## Start only database
	docker-compose up -d postgres

# Health checks
health: ## Check health of all services
	@echo "Checking service health..."
	@echo "Backend: $$(curl -s http://localhost:8080/actuator/health | grep -o '\"status\":\"[^\"]*\"' || echo 'DOWN')"
	@echo "Frontend: $$(curl -s http://localhost/health || echo 'DOWN')"
	@echo "Database: $$(docker-compose exec postgres pg_isready -U postgres >/dev/null 2>&1 && echo 'UP' || echo 'DOWN')"
	@echo "Redis: $$(docker-compose exec redis redis-cli ping 2>/dev/null || echo 'DOWN')"
# Development helpers
shell-backend: ## Open shell in backend container
	docker-compose exec backend sh

shell-frontend: ## Open shell in frontend container
	docker-compose exec frontend sh

shell-db: ## Open shell in database container
	docker-compose exec postgres sh

# Quick setup
setup: ## Initial setup (copy env file and start services)
	@if [ ! -f .env ]; then cp docker/env.example .env; echo "Created .env file from template"; fi
	@echo "Starting services..."
	@$(MAKE) up-build
	@echo "Setup complete! Access the application at http://localhost"

# Production deployment
prod: ## Deploy for production
	@echo "Deploying for production..."
	@$(MAKE) clean
	@$(MAKE) up-build
	@echo "Production deployment complete!"

# Monitoring
stats: ## Show resource usage statistics
	docker stats

# Maintenance
prune: ## Clean up unused Docker resources
	docker system prune -f

prune-all: ## Clean up all Docker resources (including volumes)
	docker system prune -af --volumes
