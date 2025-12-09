# Manuel d'Utilisation - EarthSafe_SOA

## Table des Matières
1. [Installation](#1-installation)
2. [Configuration](#2-configuration)
3. [Démarrage des Services](#3-démarrage-des-services)
4. [Utilisation des API](#4-utilisation-des-api)
5. [Scénarios d'Utilisation](#5-scénarios-dutilisation)
6. [Résolution de Problèmes](#6-résolution-de-problèmes)
7. [Maintenance](#7-maintenance)

---

## 1. Installation

### 1.1 Prérequis

#### Logiciels Requis
- **Docker Desktop** (version 20.10+)
  - Windows: https://docs.docker.com/desktop/install/windows-install/
  - Mac: https://docs.docker.com/desktop/install/mac-install/
  - Linux: https://docs.docker.com/desktop/install/linux-install/
- **Git** (pour cloner le projet)

#### Configurations Système Minimales
- RAM: 8 GB minimum
- Espace disque: 10 GB
- Processeur: 4 cœurs recommandés

### 1.2 Installation de Docker

**Windows/Mac**:
1. Télécharger Docker Desktop
2. Exécuter l'installateur
3. Redémarrer l'ordinateur
4. Vérifier l'installation:
```bash
docker --version
docker-compose --version
```

**Linux (Ubuntu/Debian)**:
```bash
# Installer Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Installer Docker Compose
sudo apt-get install docker-compose-plugin

# Ajouter l'utilisateur au groupe docker
sudo usermod -aG docker $USER
```

### 1.3 Clonage du Projet

```bash
# Cloner le dépôt
git clone https://github.com/your-org/EarthSafe_SOA.git
cd EarthSafe_SOA
```

---

## 2. Configuration

### 2.1 Variables d'Environnement

Créer un fichier `.env` dans le dossier `docker/`:

```env
# Database Configuration
POSTGRES_USER=earthsafe
POSTGRES_PASSWORD=earthsafe123
POSTGRES_DB=earthsafe

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production
JWT_EXPIRATION=86400

# SMTP Configuration (pour notifications)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=your-email@gmail.com
SMTP_PASSWORD=your-app-password
SMTP_FROM=noreply@earthsafe.com

# Service Ports
API_GATEWAY_PORT=8080
AUTH_SERVICE_PORT=8081
SENSOR_SERVICE_PORT=8082
ANALYSIS_SERVICE_PORT=8083
NOTIFICATION_SERVICE_PORT=8084
```

### 2.2 Configuration SMTP (Email)

Pour Gmail:
1. Activer l'authentification à 2 facteurs
2. Générer un "mot de passe d'application"
3. Utiliser ce mot de passe dans `SMTP_PASSWORD`

Pour d'autres fournisseurs, ajuster `SMTP_HOST` et `SMTP_PORT`.

---

## 3. Démarrage des Services

### 3.1 Premier Démarrage

```bash
# Naviguer vers le dossier docker
cd docker

# Construire et démarrer tous les services
docker-compose up --build
```

**Note**: Le premier démarrage peut prendre 5-10 minutes pour télécharger toutes les images et construire les services.

### 3.2 Démarrages Ultérieurs

```bash
# Démarrer en arrière-plan
docker-compose up -d

# Voir les logs
docker-compose logs -f

# Voir les logs d'un service spécifique
docker-compose logs -f auth-service
```

### 3.3 Arrêt des Services

```bash
# Arrêter les services
docker-compose down

# Arrêter et supprimer les volumes (⚠️ supprime les données)
docker-compose down -v
```

### 3.4 Vérification du Statut

```bash
# Vérifier que tous les services sont lancés
docker-compose ps

# Devrait afficher:
# auth-service         Up
# sensor-data-service  Up
# analysis-service     Up
# notification-service Up
# api-gateway         Up
# postgres-auth       Up
# postgres-sensor     Up
# postgres-analysis   Up
# postgres-notif      Up
```

### 3.5 Health Checks

Vérifier la santé des services:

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

---

## 4. Utilisation des API

### 4.1 Authentification

#### Inscription d'un Utilisateur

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

**Réponse**:
```json
{
  "id": 1,
  "username": "admin",
  "email": "admin@earthsafe.com",
  "role": "ADMIN",
  "message": "User registered successfully"
}
```

#### Connexion

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin123!"
  }'
```

**Réponse**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "role": "ADMIN",
  "expiresIn": 86400
}
```

**Important**: Sauvegarder le token pour les prochaines requêtes.

### 4.2 Gestion des Capteurs

#### Créer un Capteur

```bash
export TOKEN="votre-token-jwt"

curl -X POST http://localhost:8080/api/sensors \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Temperature Sensor - Zone A",
    "type": "temperature",
    "location": "Building 1, Floor 2"
  }'
```

#### Enregistrer une Lecture

```bash
curl -X POST http://localhost:8080/api/sensors/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "value": 28.5,
    "unit": "celsius",
    "metadata": {
      "humidity": 65,
      "pressure": 1013
    }
  }'
```

#### Récupérer les Lectures

```bash
# Dernières 100 lectures
curl -X GET "http://localhost:8080/api/sensors/1/readings" \
  -H "Authorization: Bearer $TOKEN"

# Lectures sur une période
curl -X GET "http://localhost:8080/api/sensors/1/readings?start=2024-01-01T00:00:00Z&end=2024-01-31T23:59:59Z" \
  -H "Authorization: Bearer $TOKEN"
```

### 4.3 Service d'Analyse (SOAP)

#### Analyser les Données (via SoapUI ou curl)

```bash
curl -X POST http://localhost:8080/ws/analysis \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: text/xml" \
  -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ana="http://earthsafe.com/analysis">
   <soapenv:Header/>
   <soapenv:Body>
      <ana:AnalyzeSensorDataRequest>
         <ana:sensorId>1</ana:sensorId>
         <ana:analysisType>ANOMALY_DETECTION</ana:analysisType>
      </ana:AnalyzeSensorDataRequest>
   </soapenv:Body>
</soapenv:Envelope>'
```

### 4.4 Service de Notification

#### Envoyer une Notification

```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "recipient": "operator@earthsafe.com",
    "subject": "Alerte Température Élevée",
    "message": "Le capteur 1 a détecté une température de 35°C",
    "type": "email"
  }'
```

#### Consulter l'Historique

```bash
curl -X GET "http://localhost:8080/api/notifications/history?limit=50" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 5. Scénarios d'Utilisation

### 5.1 Scénario Complet: Surveillance d'Inondation

**Étape 1: Créer un utilisateur opérateur**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "operator1",
    "email": "operator@earthsafe.com",
    "password": "Operator123!",
    "role": "OPERATOR"
  }'
```

**Étape 2: Se connecter et obtenir le token**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "operator1",
    "password": "Operator123!"
  }' | jq -r '.token' > token.txt

export TOKEN=$(cat token.txt)
```

**Étape 3: Créer un capteur de niveau d'eau**
```bash
curl -X POST http://localhost:8080/api/sensors \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Water Level Sensor - River Point 1",
    "type": "water_level",
    "location": "River Main, GPS: 48.8566, 2.3522"
  }'
```

**Étape 4: Simuler des lectures croissantes**
```bash
# Lecture normale
curl -X POST http://localhost:8080/api/sensors/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"value": 2.5, "unit": "meters"}'

# Lecture élevée
curl -X POST http://localhost:8080/api/sensors/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"value": 4.8, "unit": "meters"}'

# Lecture critique
curl -X POST http://localhost:8080/api/sensors/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"value": 6.2, "unit": "meters"}'
```

**Étape 5: Analyser les données (SOAP)**
```bash
# Appel au service d'analyse
curl -X POST http://localhost:8080/ws/analysis \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: text/xml" \
  -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ana="http://earthsafe.com/analysis">
   <soapenv:Body>
      <ana:GetRiskScoreRequest>
         <ana:sensorId>1</ana:sensorId>
         <ana:timeRange>1</ana:timeRange>
      </ana:GetRiskScoreRequest>
   </soapenv:Body>
</soapenv:Envelope>'
```

**Étape 6: Vérifier les notifications envoyées**
```bash
curl -X GET "http://localhost:8080/api/notifications/history" \
  -H "Authorization: Bearer $TOKEN"
```

### 5.2 Utilisation avec Postman

Un fichier de collection Postman est disponible: `documentation/EarthSafe_Postman_Collection.json`

**Import**:
1. Ouvrir Postman
2. File → Import
3. Sélectionner le fichier JSON
4. La collection "EarthSafe_SOA" apparaît

**Configuration**:
1. Créer une variable d'environnement `baseUrl` = `http://localhost:8080`
2. Créer une variable `token` (sera définie automatiquement après login)

---

## 6. Résolution de Problèmes

### 6.1 Problèmes Courants

#### Service ne démarre pas

**Symptôme**: `docker-compose ps` montre un service "Exit 1"

**Solution**:
```bash
# Voir les logs du service
docker-compose logs service-name

# Reconstruire le service
docker-compose up --build service-name
```

#### Erreur de connexion à la base de données

**Symptôme**: "Connection refused" ou "Authentication failed"

**Solution**:
```bash
# Vérifier que PostgreSQL est lancé
docker-compose ps | grep postgres

# Redémarrer les bases de données
docker-compose restart postgres-auth postgres-sensor postgres-analysis postgres-notif

# Attendre 10 secondes puis redémarrer les services
docker-compose restart auth-service sensor-data-service analysis-service notification-service
```

#### Port déjà utilisé

**Symptôme**: "Bind for 0.0.0.0:8080 failed: port is already allocated"

**Solution**:
```bash
# Trouver le processus utilisant le port
# Windows
netstat -ano | findstr :8080

# Linux/Mac
lsof -i :8080

# Modifier le port dans docker-compose.yml ou arrêter l'application conflictuelle
```

#### Token JWT expiré

**Symptôme**: "401 Unauthorized" ou "Token expired"

**Solution**:
```bash
# Se reconnecter pour obtenir un nouveau token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "your-username", "password": "your-password"}'
```

### 6.2 Commandes de Diagnostic

```bash
# Vérifier l'utilisation des ressources
docker stats

# Voir tous les conteneurs (même arrêtés)
docker ps -a

# Inspecter un conteneur
docker inspect container-name

# Accéder au shell d'un conteneur
docker exec -it container-name /bin/bash

# Voir les réseaux Docker
docker network ls

# Nettoyer les ressources inutilisées
docker system prune -a
```

### 6.3 Réinitialisation Complète

```bash
# ⚠️ ATTENTION: Supprime TOUTES les données

# Arrêter tous les services
docker-compose down -v

# Supprimer les images
docker-compose down --rmi all

# Reconstruire depuis zéro
docker-compose up --build
```

---

## 7. Maintenance

### 7.1 Sauvegarde des Données

#### Sauvegarde Manuelle (PostgreSQL)

```bash
# Sauvegarder la base auth
docker exec postgres-auth pg_dump -U earthsafe earthsafe > backup-auth-$(date +%Y%m%d).sql

# Sauvegarder la base sensor
docker exec postgres-sensor pg_dump -U earthsafe earthsafe > backup-sensor-$(date +%Y%m%d).sql

# Sauvegarder la base analysis
docker exec postgres-analysis pg_dump -U earthsafe earthsafe > backup-analysis-$(date +%Y%m%d).sql

# Sauvegarder la base notification
docker exec postgres-notif pg_dump -U earthsafe earthsafe > backup-notif-$(date +%Y%m%d).sql
```

#### Restauration

```bash
# Restaurer la base auth
docker exec -i postgres-auth psql -U earthsafe earthsafe < backup-auth-20240115.sql
```

### 7.2 Mise à Jour des Services

```bash
# Mettre à jour le code
git pull origin main

# Reconstruire les services modifiés
docker-compose up --build service-name
```

### 7.3 Monitoring

#### Logs en Temps Réel

```bash
# Tous les services
docker-compose logs -f

# Service spécifique
docker-compose logs -f auth-service

# Dernières 100 lignes
docker-compose logs --tail=100 auth-service
```

#### Métriques de Performance

```bash
# Utilisation CPU/RAM
docker stats

# Espace disque
docker system df
```

### 7.4 Optimisation

#### Augmenter la Mémoire Docker

**Windows/Mac**:
1. Docker Desktop → Settings → Resources
2. Augmenter "Memory" à 4-6 GB
3. Apply & Restart

#### Nettoyer les Ressources

```bash
# Supprimer les images non utilisées
docker image prune -a

# Supprimer les volumes non utilisés
docker volume prune

# Nettoyage complet
docker system prune --volumes
```

---

## 8. Annexes

### 8.1 Rôles Utilisateurs

| Rôle | Permissions |
|------|------------|
| ADMIN | Accès complet à tous les services |
| OPERATOR | Gestion des capteurs, consultations des analyses, envoi de notifications |
| CITIZEN | Consultation des données publiques uniquement |

### 8.2 Types de Capteurs Supportés

- `temperature` - Température (celsius/fahrenheit)
- `humidity` - Humidité (%)
- `water_level` - Niveau d'eau (meters)
- `air_quality` - Qualité de l'air (AQI)
- `pressure` - Pression atmosphérique (hPa)

### 8.3 Codes d'Erreur

| Code | Description |
|------|-------------|
| 400 | Bad Request - Corps de requête invalide |
| 401 | Unauthorized - Token manquant ou invalide |
| 403 | Forbidden - Permissions insuffisantes |
| 404 | Not Found - Ressource non trouvée |
| 500 | Internal Server Error - Erreur serveur |

### 8.4 Support et Contact

Pour toute question ou problème:
- Email: support@earthsafe.com
- Documentation: https://docs.earthsafe.com
- Issues GitHub: https://github.com/your-org/EarthSafe_SOA/issues
