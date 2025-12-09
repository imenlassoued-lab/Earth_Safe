# EarthSafe_SOA

## Overview
EarthSafe_SOA is a Service-Oriented Architecture (SOA) project designed for environmental monitoring and disaster prevention. The system collects sensor data, analyzes environmental conditions, and sends notifications when anomalies are detected.

## Architecture

### Services
1. **Auth Service** (Spring Boot REST) - Handles user authentication and JWT token management
2. **Sensor Data Service** (Node.js REST) - Manages environmental sensor data collection and storage
3. **Analysis Service** (Java SOAP) - Performs data analysis to detect environmental anomalies
4. **Notification Service** (Python REST) - Sends alerts and notifications to users

### API Gateway
- Routes requests to appropriate services
- Handles load balancing and service discovery
- Implements rate limiting and security

## Technology Stack
- **Java/Spring Boot** - Auth Service, Analysis Service (SOAP)
- **Node.js/Express** - Sensor Data Service
- **Python/FastAPI** - Notification Service
- **Spring Cloud Gateway** - API Gateway
- **Docker & Docker Compose** - Containerization
- **PostgreSQL** - Database for services
- **JWT** - Authentication tokens

## Quick Start

### Prerequisites
- Docker Desktop
- Java 17+
- Node.js 16+
- Python 3.9+
- Maven 3.6+

### Development Setup
```bash
# Clone the repository
cd EarthSafe_SOA

# Start all services with Docker Compose
cd docker
docker-compose up --build

# Access the API Gateway
http://localhost:8080
```

### Service Endpoints
- **API Gateway**: http://localhost:8080
- **Auth Service**: http://localhost:8081
- **Sensor Data Service**: http://localhost:8082
- **Analysis Service**: http://localhost:8083
- **Notification Service**: http://localhost:8084

## Project Structure
```
EarthSafe_SOA/
├── documentation/          # Project documentation
├── services/              # Microservices
│   ├── auth-service/
│   ├── sensor-data-service/
│   ├── analysis-service/
│   └── notification-service/
├── docker/                # Docker configurations
├── presentations/         # Project presentations
└── README.md
```

## Documentation
- [Cahier des Charges](documentation/cahier-des-charges.md) - Project specifications
- [Specifications Techniques](documentation/specifications-techniques.md) - Technical details
- [Manuel d'Utilisation](documentation/manuel-utilisation.md) - User guide

## Development Team
EarthSafe_SOA Development Team

## License
Academic Project
