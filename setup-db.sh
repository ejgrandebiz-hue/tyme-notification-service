#!/bin/bash

# Configuration - Matching your application.yml
DB_NAME="notification_db"
DB_USER="username"
DB_PASS="password"
CONTAINER_NAME="tyme-notification-db"

echo "Starting Tyme Notification Service Database Setup..."

# 1. Cleanup: Stop and remove existing container if it exists
if [ "$(docker ps -aq -f name=$CONTAINER_NAME)" ]; then
    echo "Stopping and removing existing container: $CONTAINER_NAME..."
    docker rm -f $CONTAINER_NAME
fi

# 2. Run the Docker container
echo "Creating new PostgreSQL 15 container..."
docker run --name $CONTAINER_NAME \
  -e POSTGRES_DB=$DB_NAME \
  -e POSTGRES_USER=$DB_USER \
  -e POSTGRES_PASSWORD=$DB_PASS \
  -p 5432:5432 \
  -d postgres:15-alpine

# 3. Wait for Postgres to be ready for connections
echo "Waiting for database to initialize (this may take a few seconds)..."
until docker exec $CONTAINER_NAME pg_isready -U $DB_USER; do
  sleep 2
done

# 4. Seed Multi-Variance Data
echo "Seeding multi-variance user data..."
docker exec -i $CONTAINER_NAME psql -U $DB_USER -d $DB_NAME << EOF
-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create Table (Matching JPA Entity with UUID)
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(50),
    preferred_channel VARCHAR(20) NOT NULL
);

-- Clear existing data
TRUNCATE TABLE users;

-- Insert Multi-Variance Users
INSERT INTO users (id, name, email, phone_number, preferred_channel) VALUES
-- Standard Email User
('550e8400-e29b-41d4-a716-446655440000', 'Alice Emailer', 'alice@example.com', '+123456789', 'EMAIL'),

-- Standard SMS User
('6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'Bob Texter', 'bob@example.com', '+987654321', 'SMS'),

-- User with Missing Phone (Email Preference)
('70e28f30-071a-4c73-8993-12e96476566d', 'Charlie NoPhone', 'charlie@gmail.com', NULL, 'EMAIL'),

-- User with Missing Email (SMS Preference)
('89765103-294b-4b1d-876e-55c328905b6a', 'Diana NoEmail', NULL, '+447700900000', 'SMS'),

-- Power User (Has both data points)
('a1b2c3d4-e5f6-4a5b-bcde-f1e2d3c4b5a6', 'Edward Pro', 'edward@corp.com', '+111222333', 'EMAIL');

-- Show result
SELECT * FROM users;
EOF

echo "Database is ready and seeded for tyme-notification-service!"