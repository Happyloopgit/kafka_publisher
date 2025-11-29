#!/bin/bash

# Start Kafka using Docker Compose
# This script starts the local Kafka environment for development/testing

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "Starting Kafka environment..."
echo "========================================"

cd "$PROJECT_DIR"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker is not running. Please start Docker and try again."
    exit 1
fi

# Start the containers
docker-compose up -d

echo ""
echo "Waiting for Kafka to be ready..."
sleep 10

# Check if Kafka is ready
if docker-compose exec -T kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1; then
    echo ""
    echo "========================================"
    echo "Kafka is ready!"
    echo ""
    echo "Services running:"
    echo "  - Kafka broker: localhost:9092"
    echo "  - Zookeeper: localhost:2181"
    echo "  - Kafka UI: http://localhost:8080"
    echo ""
    echo "To stop: docker-compose down"
    echo "========================================"
else
    echo ""
    echo "Kafka is starting up. It may take a moment to be fully ready."
    echo "Check status with: docker-compose ps"
fi
