# EarthSafe_SOA Docker Configuration

This directory contains the Docker Compose configuration for the entire EarthSafe SOA project.

## Quick Start

```bash
# Start all services
docker-compose up --build

# Start in detached mode
docker-compose up -d --build

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: deletes all data)
docker-compose down -v
```

## Services

### Databases (PostgreSQL)
- **postgres-auth** - Port 5432 (Auth Service database)
- **postgres-sensor** - Port 5433 (Sensor Data Service database)
- **postgres-analysis** - Port 5434 (Analysis Service database)
- **postgres-notif** - Port 5435 (Notification Service database)

### Microservices
- **auth-service** - Port 8081 (Spring Boot + JWT)
- **sensor-data-service** - Port 8082 (Node.js + Express)
- **analysis-service** - Port 8083 (Java SOAP + JAX-WS)
- **notification-service** - Port 8084 (Python + FastAPI)

### API Gateway
- **api-gateway** - Port 8080 (Spring Cloud Gateway)

## Environment Variables

Create a `.env` file in this directory for custom configuration:

```env
# SMTP Configuration (optional, for email notifications)
SMTP_USER=your-email@gmail.com
SMTP_PASSWORD=your-app-password
```

## Health Checks

All services expose health check endpoints:

```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8081/actuator/health

# Sensor Data Service
curl http://localhost:8082/health

# Analysis Service
curl http://localhost:8083/actuator/health

# Notification Service
curl http://localhost:8084/health
```

## Networking

All services communicate via the `earthsafe-network` Docker network. Services can reach each other using their service names (e.g., `http://auth-service:8081`).

## Data Persistence

Data is persisted using Docker volumes:
- `postgres-auth-data`
- `postgres-sensor-data`
- `postgres-analysis-data`
- `postgres-notif-data`

## Troubleshooting

### Service won't start
```bash
# Check service logs
docker-compose logs service-name

# Rebuild specific service
docker-compose up --build service-name
```

### Database connection issues
```bash
# Check database health
docker-compose ps

# Restart databases
docker-compose restart postgres-auth postgres-sensor postgres-analysis postgres-notif
```

### Port conflicts
If ports are already in use, modify the port mappings in `docker-compose.yml`:
```yaml
ports:
  - "new-port:internal-port"
```

## Development

For development, you can run services individually:

```bash
# Just databases
docker-compose up postgres-auth postgres-sensor postgres-analysis postgres-notif

# Specific service
docker-compose up auth-service
```
