# Spécifications Techniques - EarthSafe_SOA

## 1. Vue d'Ensemble de l'Architecture

### 1.1 Diagramme d'Architecture
```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────────┐
│        API Gateway (8080)           │
│    Spring Cloud Gateway             │
└──────┬──────────────────────────────┘
       │
       ├─────────────┬──────────────┬──────────────┐
       ▼             ▼              ▼              ▼
┌─────────────┐┌──────────────┐┌────────────┐┌──────────────┐
│Auth Service ││Sensor Data   ││Analysis    ││Notification  │
│(8081)       ││Service(8082) ││Service     ││Service(8084) │
│Spring Boot  ││Node.js       ││(8083)SOAP  ││Python        │
└──────┬──────┘└──────┬───────┘└─────┬──────┘└──────┬───────┘
       │              │               │              │
       ▼              ▼               ▼              ▼
   [Auth DB]    [Sensor DB]     [Analysis DB]  [Notif DB]
  PostgreSQL    PostgreSQL      PostgreSQL     PostgreSQL
```

## 2. Spécifications par Service

---

## 2.1 Auth Service (Spring Boot)

### Responsabilités
- Authentification et autorisation
- Gestion des utilisateurs
- Génération et validation JWT

### Technologies
- **Framework**: Spring Boot 3.2.0
- **Sécurité**: Spring Security + JWT
- **Base de données**: PostgreSQL
- **ORM**: Spring Data JPA
- **Port**: 8081

### Modèle de Données

#### Table: users
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### API Endpoints

#### POST /api/auth/register
**Description**: Inscription d'un nouvel utilisateur

**Request Body**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "securePassword123",
  "role": "OPERATOR"
}
```

**Response**:
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "OPERATOR",
  "message": "User registered successfully"
}
```

#### POST /api/auth/login
**Description**: Connexion utilisateur

**Request Body**:
```json
{
  "username": "john_doe",
  "password": "securePassword123"
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "john_doe",
  "role": "OPERATOR",
  "expiresIn": 86400
}
```

#### GET /api/auth/validate
**Description**: Validation du token JWT

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "valid": true,
  "username": "john_doe",
  "role": "OPERATOR"
}
```

### Configuration JWT
- **Secret**: Configurable via variable d'environnement
- **Expiration**: 24 heures
- **Algorithme**: HS256

---

## 2.2 Sensor Data Service (Node.js)

### Responsabilités
- Collecte des données de capteurs
- Stockage et récupération des données
- Agrégation temporelle

### Technologies
- **Runtime**: Node.js 18+
- **Framework**: Express.js
- **Base de données**: PostgreSQL
- **ORM**: Sequelize
- **Port**: 8082

### Modèle de Données

#### Table: sensors
```sql
CREATE TABLE sensors (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    location VARCHAR(200),
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### Table: sensor_readings
```sql
CREATE TABLE sensor_readings (
    id BIGSERIAL PRIMARY KEY,
    sensor_id INTEGER REFERENCES sensors(id),
    value DECIMAL(10,2) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    metadata JSONB
);
```

### API Endpoints

#### POST /api/sensors
**Description**: Créer un nouveau capteur

**Request Body**:
```json
{
  "name": "Temperature Sensor 1",
  "type": "temperature",
  "location": "Zone A - Building 1"
}
```

**Response**:
```json
{
  "id": 1,
  "name": "Temperature Sensor 1",
  "type": "temperature",
  "location": "Zone A - Building 1",
  "status": "active"
}
```

#### POST /api/sensors/:id/readings
**Description**: Enregistrer une lecture de capteur

**Request Body**:
```json
{
  "value": 25.5,
  "unit": "celsius",
  "metadata": {
    "humidity": 60
  }
}
```

#### GET /api/sensors/:id/readings
**Description**: Récupérer les lectures d'un capteur

**Query Params**:
- `start`: Date de début (ISO 8601)
- `end`: Date de fin (ISO 8601)
- `limit`: Nombre de résultats (défaut: 100)

**Response**:
```json
{
  "sensorId": 1,
  "readings": [
    {
      "id": 1,
      "value": 25.5,
      "unit": "celsius",
      "timestamp": "2024-01-15T10:30:00Z",
      "metadata": {"humidity": 60}
    }
  ],
  "total": 150
}
```

---

## 2.3 Analysis Service (Java SOAP)

### Responsabilités
- Analyse des données capteurs
- Détection d'anomalies
- Calcul de scores de risque
- Génération de rapports

### Technologies
- **Framework**: Spring Boot avec JAX-WS
- **SOAP**: JAX-WS (Java API for XML Web Services)
- **Base de données**: PostgreSQL
- **Port**: 8083
- **WSDL**: http://localhost:8083/ws/analysis?wsdl

### Modèle de Données

#### Table: analysis_results
```sql
CREATE TABLE analysis_results (
    id BIGSERIAL PRIMARY KEY,
    sensor_id INTEGER NOT NULL,
    analysis_type VARCHAR(50) NOT NULL,
    risk_score DECIMAL(3,2),
    anomaly_detected BOOLEAN DEFAULT false,
    details JSONB,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### SOAP Operations

#### analyzeSensorData
**Description**: Analyse les données d'un capteur

**Request (SOAP)**:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ana="http://earthsafe.com/analysis">
   <soapenv:Header/>
   <soapenv:Body>
      <ana:AnalyzeSensorDataRequest>
         <ana:sensorId>1</ana:sensorId>
         <ana:dataPoints>
            <ana:reading>
               <ana:value>25.5</ana:value>
               <ana:timestamp>2024-01-15T10:30:00Z</ana:timestamp>
            </ana:reading>
         </ana:dataPoints>
         <ana:analysisType>ANOMALY_DETECTION</ana:analysisType>
      </ana:AnalyzeSensorDataRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Response (SOAP)**:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
   <soapenv:Body>
      <ana:AnalyzeSensorDataResponse>
         <ana:analysisId>123</ana:analysisId>
         <ana:riskScore>0.75</ana:riskScore>
         <ana:anomalyDetected>true</ana:anomalyDetected>
         <ana:recommendation>High temperature detected. Immediate action required.</ana:recommendation>
      </ana:AnalyzeSensorDataResponse>
   </soapenv:Body>
</soapenv:Envelope>
```

#### getRiskScore
**Description**: Calcule le score de risque pour un capteur

**Request**:
```xml
<ana:GetRiskScoreRequest>
   <ana:sensorId>1</ana:sensorId>
   <ana:timeRange>24</ana:timeRange>
</ana:GetRiskScoreRequest>
```

**Response**:
```xml
<ana:GetRiskScoreResponse>
   <ana:sensorId>1</ana:sensorId>
   <ana:riskScore>0.85</ana:riskScore>
   <ana:riskLevel>HIGH</ana:riskLevel>
</ana:GetRiskScoreResponse>
```

---

## 2.4 Notification Service (Python FastAPI)

### Responsabilités
- Envoi de notifications par email
- Gestion des templates de messages
- Historique des notifications

### Technologies
- **Framework**: FastAPI
- **Base de données**: PostgreSQL
- **ORM**: SQLAlchemy
- **Email**: SMTP (smtplib)
- **Port**: 8084

### Modèle de Données

#### Table: notifications
```sql
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    recipient VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'pending',
    sent_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### Table: notification_templates
```sql
CREATE TABLE notification_templates (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    subject VARCHAR(255) NOT NULL,
    template TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### API Endpoints

#### POST /api/notifications/send
**Description**: Envoyer une notification

**Request Body**:
```json
{
  "recipient": "admin@earthsafe.com",
  "subject": "High Risk Alert",
  "message": "Sensor ID 1 detected anomaly with risk score 0.85",
  "type": "email"
}
```

**Response**:
```json
{
  "id": 1,
  "status": "sent",
  "sentAt": "2024-01-15T10:35:00Z"
}
```

#### POST /api/notifications/send-template
**Description**: Envoyer une notification basée sur un template

**Request Body**:
```json
{
  "recipient": "admin@earthsafe.com",
  "templateName": "anomaly_alert",
  "variables": {
    "sensorId": 1,
    "riskScore": 0.85,
    "location": "Zone A"
  }
}
```

#### GET /api/notifications/history
**Description**: Récupérer l'historique des notifications

**Query Params**:
- `limit`: Nombre de résultats
- `offset`: Pagination
- `status`: Filtrer par statut

---

## 2.5 API Gateway (Spring Cloud Gateway)

### Responsabilités
- Point d'entrée unique
- Routage vers les services
- Authentification centralisée
- Rate limiting

### Technologies
- **Framework**: Spring Cloud Gateway
- **Port**: 8080

### Routes Configuration

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: http://auth-service:8081
          predicates:
            - Path=/api/auth/**
          
        - id: sensor-service
          uri: http://sensor-data-service:8082
          predicates:
            - Path=/api/sensors/**
          filters:
            - JwtAuthenticationFilter
          
        - id: analysis-service
          uri: http://analysis-service:8083
          predicates:
            - Path=/ws/analysis/**
          filters:
            - JwtAuthenticationFilter
          
        - id: notification-service
          uri: http://notification-service:8084
          predicates:
            - Path=/api/notifications/**
          filters:
            - JwtAuthenticationFilter
```

### Filtres
- **JwtAuthenticationFilter**: Validation du token JWT
- **RateLimitFilter**: Limite de 100 requêtes/minute par utilisateur
- **LoggingFilter**: Logging de toutes les requêtes

---

## 3. Communication entre Services

### 3.1 Flux de Données

**Scénario: Détection d'Anomalie**
1. Client → API Gateway → Sensor Data Service: Enregistrement de lecture
2. Sensor Data Service → Analysis Service (SOAP): Demande d'analyse
3. Analysis Service → Notification Service (REST): Demande d'envoi d'alerte
4. Notification Service → Client (Email): Envoi de notification

### 3.2 Sécurité
- Toutes les requêtes (sauf /api/auth/login et /api/auth/register) nécessitent un JWT
- Communication inter-services via réseau Docker interne
- Variables sensibles via variables d'environnement

### 3.3 Gestion des Erreurs
- Codes HTTP standards
- Format d'erreur uniforme:
```json
{
  "error": "Error type",
  "message": "Detailed error message",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/sensors/1"
}
```

---

## 4. Configuration Docker

### 4.1 Variables d'Environnement

**Auth Service**:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION`

**Sensor Data Service**:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `NODE_ENV`

**Analysis Service**:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`

**Notification Service**:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`

### 4.2 Réseau Docker
- Réseau interne: `earthsafe-network`
- Services communiquent via noms de conteneurs

---

## 5. Tests et Qualité

### 5.1 Tests Unitaires
- Auth Service: JUnit 5
- Sensor Data Service: Jest
- Analysis Service: JUnit 5
- Notification Service: Pytest

### 5.2 Tests d'Intégration
- Postman/Newman pour tests REST
- SoapUI pour tests SOAP

### 5.3 Couverture de Code
- Objectif: > 70%

---

## 6. Monitoring et Logs

### 6.1 Logs
- Format JSON structuré
- Niveaux: DEBUG, INFO, WARN, ERROR
- Stockage: Console + fichiers

### 6.2 Health Checks
- Tous les services exposent `/actuator/health` (Spring Boot)
- Ou `/health` (Node.js, Python)

---

## 7. Performance

### 7.1 Optimisations
- Connexions pooling pour bases de données
- Caching (Redis optionnel)
- Indexes sur colonnes fréquemment recherchées

### 7.2 Scalabilité
- Services stateless (sauf DB)
- Possibilité de déployer plusieurs instances
- Load balancing via API Gateway
