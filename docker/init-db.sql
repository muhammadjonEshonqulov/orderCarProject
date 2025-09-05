-- Database initialization script for OrderCar Management System
-- This script creates the database and initial data

-- Create database if it doesn't exist (PostgreSQL syntax)
SELECT 'CREATE DATABASE ordercar_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ordercar_db')\gexec

-- Connect to the database
\c ordercar_db;

-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create initial admin user data (will be handled by Spring Boot DataInitializer)
-- This is just a placeholder for any additional database setup
