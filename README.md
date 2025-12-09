# EarthSafe_SOA

> **Service-Oriented Architecture (SOA) Project for Environmental Monitoring and Disaster Prevention**

## 📋 Overview

EarthSafe_SOA is a comprehensive microservices-based platform designed for real-time environmental monitoring, data analysis, and alerting. The system collects data from various sensors, analyzes it for anomalies, and sends notifications when critical conditions are detected.

### Key Features

✅ **Authentication & Authorization** - Secure JWT-based user management  
✅ **Real-time Sensor Data Collection** - IoT sensor data management  
✅ **Intelligent Analysis** - SOAP-based environmental data analysis  
✅ **Multi-channel Notifications** - Email and SMS alert system  
✅ **API Gateway** - Unified entry point with routing  
✅ **Containerized Deployment** - Full Docker support  

## 🏗️ Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────────┐
│     API Gateway (8080)              │
│   Spring Cloud Gateway              │
└──────┬──────────────────────────────┘
       │
       ├─────────────┬──────────────┬──────────────┐
       ▼             ▼              ▼              ▼
┌────────────┐┌──────────────┐┌───────────┐┌──────────────┐
│Auth Service││Sensor Data   ││Analysis   ││Notification  │
│(8081)      ││Service(8082) ││Service    ││Service(8084) │
│Spring Boot ││Node.js       ││(8083)SOAP ││Python        │
└─────┬──────┘└──────┬───────┘└─────┬─────┘└──────┬───────┘
      │              │               │             │
      ▼              ▼               ▼             ▼
  [Auth DB]     [Sensor DB]    [Analysis DB]  [Notif DB]
 PostgreSQL     PostgreSQL     PostgreSQL    PostgreSQL
```

## 🛠️ Technology Stack

| Component | Technology | Description |
|-----------|-----------|-------------|
| **Auth Service** | Spring Boot 3.2 + JWT | User authentication and authorization |
| **Sensor Data Service** | Node.js 18 + Express | Sensor data collection and storage |
| **Analysis Service** | Java 17 + SOAP (CXF) | Environmental data analysis |
| **Notification Service** | Python 3.11 + FastAPI | Alert and notification management |
| **API Gateway** | Spring Cloud Gateway | Request routing and load balancing |
| **Databases** | PostgreSQL 15 | Data persistence for each service |
| **Containerization** | Docker + Docker Compose | Deployment and orchestration |

## 🚀 Quick Start

### Prerequisites

- Docker Desktop (20.10+)
- 8GB RAM minimum
- 10GB disk space

### Installation

```bash
# Clone the repository
git clone https://github.com/your-org/EarthSafe_SOA.git
cd EarthSafe_SOA

# Navigate to docker directory
cd docker

# Start all services
docker-compose up --build
```

### Verify Deployment

```bash
# Check all services are running
docker-compose ps

# Test API Gateway
curl http://localhost:8080/actuator/health
```

## 📡 Service Endpoints

| Service | Port | Endpoints | Documentation |
|---------|------|-----------|---------------|
| API Gateway | 8080 | All routes | `/actuator/health` |
| Auth Service | 8081 | `/api/auth/*` | [Specs](documentation/specifications-techniques.md) |
| Sensor Data | 8082 | `/api/sensors/*` | [Specs](documentation/specifications-techniques.md) |
| Analysis Service | 8083 | `/ws/analysis` | WSDL: `/ws/analysis?wsdl` |
| Notification | 8084 | `/api/notifications/*` | [Specs](documentation/specifications-techniques.md) |

## 🔐 Authentication

### Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@earthsafe.com",
    "password": "Admin123!",
    "role": "ADMIN"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin123!"
  }'
```

Save the returned JWT token for subsequent requests.

## 📊 Example Usage

### 1. Create a Sensor

```bash
export TOKEN="your-jwt-token"

curl -X POST http://localhost:8080/api/sensors \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Temperature Sensor 1",
    "type": "temperature",
    "location": "Zone A"
  }'
```

### 2. Submit Sensor Reading

```bash
curl -X POST http://localhost:8080/api/sensors/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "value": 35.5,
    "unit": "celsius"
  }'
```

### 3. Analyze Data (SOAP)

```bash
curl -X POST http://localhost:8080/ws/analysis \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: text/xml" \
  -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ana="http://earthsafe.com/analysis">
   <soapenv:Body>
      <ana:GetRiskScoreRequest>
         <ana:sensorId>1</ana:sensorId>
         <ana:timeRange>24</ana:timeRange>
      </ana:GetRiskScoreRequest>
   </soapenv:Body>
</soapenv:Envelope>'
```

### 4. Send Notification

```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "recipient": "operator@earthsafe.com",
    "subject": "High Temperature Alert",
    "message": "Temperature of 35.5°C detected",
    "type": "email"
  }'
```

## 📚 Documentation

- **[Project Specifications](documentation/cahier-des-charges.md)** - Requirements and objectives
- **[Technical Specifications](documentation/specifications-techniques.md)** - Detailed API documentation
- **[User Manual](documentation/manuel-utilisation.md)** - Setup and usage guide
- **[Docker Guide](docker/README.md)** - Docker deployment instructions

## 📁 Project Structure

```
EarthSafe_SOA/
├── documentation/          # Project documentation
│   ├── cahier-des-charges.md
│   ├── specifications-techniques.md
│   ├── manuel-utilisation.md
│   └── README.md
├── services/              # Microservices
│   ├── auth-service/      # Spring Boot + JWT
│   ├── sensor-data-service/  # Node.js + Express
│   ├── analysis-service/     # Java + SOAP
│   ├── notification-service/ # Python + FastAPI
│   └── api-gateway/       # Spring Cloud Gateway
├── docker/                # Docker configuration
│   ├── docker-compose.yml
│   └── README.md
├── presentations/         # Presentation materials
└── README.md
```

## 🧪 Testing

### Run All Tests

```bash
# Auth Service
cd services/auth-service
mvn test

# Sensor Data Service
cd services/sensor-data-service
npm test

# Analysis Service
cd services/analysis-service
mvn test

# Notification Service
cd services/notification-service
pytest
```

## 🐛 Troubleshooting

### Services Won't Start

```bash
# Check logs
docker-compose logs -f service-name

# Rebuild specific service
docker-compose up --build service-name
```

### Database Connection Issues

```bash
# Restart databases
docker-compose restart postgres-auth postgres-sensor postgres-analysis postgres-notif

# Check database health
docker-compose ps
```

### Reset Everything

```bash
# WARNING: Deletes all data
docker-compose down -v
docker-compose up --build
```

## 🤝 Contributing

This is an academic project. For collaboration:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is for academic purposes only.

## 👥 Team

EarthSafe_SOA Development Team

## 📧 Support

For questions or issues:
- Email: support@earthsafe.com
- GitHub Issues: [Create an issue](https://github.com/your-org/EarthSafe_SOA/issues)

---

**Built with ❤️ for environmental safety and disaster prevention**
