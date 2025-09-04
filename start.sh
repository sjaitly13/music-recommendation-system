#!/bin/bash

# Music Recommendation System - Quick Start Script
# This script sets up and runs the complete music recommendation system

set -e

echo "🎵 Music Recommendation System - Quick Start"
echo "=============================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    print_success "Docker and Docker Compose are installed"
}

# Check if ports are available
check_ports() {
    local ports=("3000" "5000" "8080" "5432" "6379")
    
    for port in "${ports[@]}"; do
        if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
            print_warning "Port $port is already in use. Please stop the service using this port."
        fi
    done
}

# Create necessary directories
create_directories() {
    print_status "Creating necessary directories..."
    
    mkdir -p backend/logs
    mkdir -p ml-service/logs
    mkdir -p ml-service/models
    mkdir -p frontend/build
    mkdir -p database
    mkdir -p nginx
    mkdir -p monitoring
    
    print_success "Directories created"
}

# Generate environment files
generate_env_files() {
    print_status "Generating environment files..."
    
    # Backend .env
    cat > backend/.env << EOF
# Spring Boot Configuration
SPRING_PROFILES_ACTIVE=docker
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/music_recommendation
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=password
ML_SERVICE_URL=http://ml-service:5000
REDIS_HOST=redis
REDIS_PORT=6379
EOF

    # ML Service .env
    cat > ml-service/.env << EOF
# ML Service Configuration
DATABASE_URL=postgresql://postgres:password@postgres:5432/music_recommendation
REDIS_URL=redis://redis:6379
MODEL_DIR=/app/models
DEBUG=false
EOF

    # Frontend .env
    cat > frontend/.env << EOF
# React Configuration
REACT_APP_API_URL=http://localhost:8080/api/v1
REACT_APP_ML_SERVICE_URL=http://localhost:5000
REACT_APP_ENVIRONMENT=development
EOF

    print_success "Environment files generated"
}

# Build and start services
start_services() {
    print_status "Building and starting services..."
    
    # Build images
    print_status "Building Docker images..."
    docker-compose build
    
    # Start services
    print_status "Starting services..."
    docker-compose up -d
    
    print_success "Services started successfully"
}

# Wait for services to be ready
wait_for_services() {
    print_status "Waiting for services to be ready..."
    
    # Wait for database
    print_status "Waiting for PostgreSQL..."
    while ! docker-compose exec -T postgres pg_isready -U postgres > /dev/null 2>&1; do
        sleep 2
    done
    print_success "PostgreSQL is ready"
    
    # Wait for Redis
    print_status "Waiting for Redis..."
    while ! docker-compose exec -T redis redis-cli ping > /dev/null 2>&1; do
        sleep 2
    done
    print_success "Redis is ready"
    
    # Wait for backend
    print_status "Waiting for Spring Boot backend..."
    while ! curl -f http://localhost:8080/api/v1/health > /dev/null 2>&1; do
        sleep 5
    done
    print_success "Spring Boot backend is ready"
    
    # Wait for ML service
    print_status "Waiting for ML service..."
    while ! curl -f http://localhost:5000/health > /dev/null 2>&1; do
        sleep 5
    done
    print_success "ML service is ready"
    
    # Wait for frontend
    print_status "Waiting for React frontend..."
    while ! curl -f http://localhost:3000 > /dev/null 2>&1; do
        sleep 5
    done
    print_success "React frontend is ready"
}

# Show service status
show_status() {
    print_status "Service Status:"
    echo "=================="
    
    # Check if services are running
    if docker-compose ps | grep -q "Up"; then
        print_success "All services are running"
        
        echo ""
        echo "Service URLs:"
        echo "============="
        echo "Frontend:     http://localhost:3000"
        echo "Backend API:  http://localhost:8080/api/v1"
        echo "ML Service:   http://localhost:5000"
        echo "Database:     localhost:5432"
        echo "Redis:        localhost:6379"
        
        echo ""
        echo "API Documentation:"
        echo "==================="
        echo "Backend Swagger: http://localhost:8080/swagger-ui.html"
        echo "ML Service Docs: http://localhost:5000/docs"
        
    else
        print_error "Some services are not running"
        docker-compose ps
    fi
}

# Initialize database with sample data
initialize_database() {
    print_status "Initializing database with sample data..."
    
    # This would typically run database migrations and seed data
    # For now, we'll just create a placeholder
    print_warning "Database initialization not implemented yet"
    print_warning "You may need to manually create tables and add sample data"
}

# Main execution
main() {
    echo ""
    print_status "Starting Music Recommendation System setup..."
    
    # Pre-flight checks
    check_docker
    check_ports
    
    # Setup
    create_directories
    generate_env_files
    
    # Start services
    start_services
    
    # Wait for services
    wait_for_services
    
    # Initialize database
    initialize_database
    
    # Show final status
    show_status
    
    echo ""
    print_success "🎉 Music Recommendation System is ready!"
    echo ""
    echo "Next steps:"
    echo "1. Open http://localhost:3000 in your browser"
    echo "2. Register a new user account"
    echo "3. Start rating songs to get recommendations"
    echo ""
    echo "To stop the services, run: ./stop.sh"
    echo "To view logs, run: ./logs.sh"
}

# Handle script arguments
case "${1:-}" in
    "stop")
        print_status "Stopping services..."
        docker-compose down
        print_success "Services stopped"
        ;;
    "restart")
        print_status "Restarting services..."
        docker-compose restart
        print_success "Services restarted"
        ;;
    "logs")
        print_status "Showing logs..."
        docker-compose logs -f
        ;;
    "clean")
        print_warning "This will remove all data and containers"
        read -p "Are you sure? (y/N): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            print_status "Cleaning up..."
            docker-compose down -v --remove-orphans
            docker system prune -f
            print_success "Cleanup completed"
        fi
        ;;
    "help"|"-h"|"--help")
        echo "Music Recommendation System - Quick Start Script"
        echo ""
        echo "Usage: $0 [command]"
        echo ""
        echo "Commands:"
        echo "  (no args)  Start the complete system"
        echo "  stop       Stop all services"
        echo "  restart    Restart all services"
        echo "  logs       Show service logs"
        echo "  clean      Remove all containers and data"
        echo "  help       Show this help message"
        ;;
    *)
        main
        ;;
esac
