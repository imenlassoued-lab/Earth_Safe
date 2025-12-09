# Cahier des Charges - EarthSafe_SOA

## 1. Contexte du Projet

### 1.1 Problématique
Les catastrophes environnementales (inondations, incendies, pollution) causent des dommages importants. Un système de surveillance en temps réel permet de détecter les anomalies et d'alerter rapidement les autorités et la population.

### 1.2 Objectif
Développer une plateforme SOA pour:
- Collecter des données de capteurs environnementaux
- Analyser les données pour détecter des anomalies
- Envoyer des notifications en cas de danger
- Gérer l'authentification des utilisateurs

## 2. Exigences Fonctionnelles

### 2.1 Service d'Authentification (Auth Service)
- **F1**: Inscription des utilisateurs (admin, opérateur, citoyen)
- **F2**: Connexion avec JWT
- **F3**: Validation et renouvellement des tokens
- **F4**: Gestion des rôles et permissions

### 2.2 Service de Données Capteurs (Sensor Data Service)
- **F5**: Enregistrement des données capteurs (température, humidité, qualité air, niveau eau)
- **F6**: Récupération des données par période
- **F7**: Récupération des données par type de capteur
- **F8**: Stockage historique des données

### 2.3 Service d'Analyse (Analysis Service)
- **F9**: Analyse des tendances de données
- **F10**: Détection d'anomalies (seuils dépassés)
- **F11**: Calcul de scores de risque
- **F12**: Génération de rapports d'analyse

### 2.4 Service de Notification (Notification Service)
- **F13**: Envoi de notifications par email
- **F14**: Envoi de notifications SMS (simulation)
- **F15**: Gestion des templates de messages
- **F16**: Historique des notifications envoyées

### 2.5 API Gateway
- **F17**: Routage vers les services appropriés
- **F18**: Authentification centralisée
- **F19**: Rate limiting
- **F20**: Logging centralisé

## 3. Exigences Non-Fonctionnelles

### 3.1 Performance
- Temps de réponse < 2 secondes pour 95% des requêtes
- Support de 1000 requêtes simultanées

### 3.2 Sécurité
- Authentification JWT obligatoire
- Chiffrement HTTPS pour toutes les communications
- Validation des données d'entrée

### 3.3 Disponibilité
- Disponibilité cible: 99%
- Services indépendants (isolation des pannes)

### 3.4 Scalabilité
- Architecture conteneurisée avec Docker
- Possibilité de déployer plusieurs instances

### 3.5 Maintenabilité
- Code documenté
- Tests unitaires
- Logs structurés

## 4. Architecture Technique

### 4.1 Style Architectural
- Service-Oriented Architecture (SOA)
- Microservices
- API REST (majoritaire)
- Web Service SOAP (Analysis Service)

### 4.2 Technologies
| Service | Technologie | Port |
|---------|------------|------|
| API Gateway | Spring Cloud Gateway | 8080 |
| Auth Service | Spring Boot + JWT | 8081 |
| Sensor Data Service | Node.js + Express | 8082 |
| Analysis Service | Java + SOAP | 8083 |
| Notification Service | Python + FastAPI | 8084 |

### 4.3 Base de Données
- PostgreSQL pour chaque service
- Schéma indépendant par service

## 5. Contraintes

### 5.1 Contraintes Techniques
- Utilisation obligatoire de Docker
- Respect du pattern SOA
- Au moins un service SOAP
- Authentification JWT

### 5.2 Contraintes Temporelles
- Projet académique
- Livraison: Fin du semestre

### 5.3 Contraintes de Déploiement
- Déploiement via Docker Compose
- Configuration centralisée
- Variables d'environnement pour la configuration

## 6. Livrables

### 6.1 Code Source
- 4 microservices fonctionnels
- API Gateway configuré
- Fichiers Docker et docker-compose.yml

### 6.2 Documentation
- Architecture technique
- Manuel d'utilisation
- Documentation API

### 6.3 Présentation
- Slides de soutenance
- Vidéo de démonstration

## 7. Cas d'Utilisation Principaux

### 7.1 Scénario 1: Détection d'Inondation
1. Capteur de niveau d'eau envoie des données
2. Sensor Data Service enregistre les données
3. Analysis Service détecte un seuil critique
4. Notification Service envoie des alertes

### 7.2 Scénario 2: Alerte Pollution
1. Capteur de qualité d'air transmet des données
2. Stockage dans Sensor Data Service
3. Analyse de la tendance
4. Notification si pollution dangereuse

### 7.3 Scénario 3: Surveillance Continue
1. Utilisateur s'authentifie
2. Consultation du dashboard
3. Visualisation des données en temps réel
4. Téléchargement de rapports

## 8. Critères de Succès

- ✓ Tous les services déployables avec Docker
- ✓ Communication entre services fonctionnelle
- ✓ Authentification JWT opérationnelle
- ✓ Détection d'anomalies fonctionnelle
- ✓ Envoi de notifications réussi
- ✓ Documentation complète
- ✓ Démonstration réussie

## 9. Risques et Mitigation

| Risque | Impact | Mitigation |
|--------|--------|------------|
| Problèmes d'intégration | Élevé | Tests d'intégration réguliers |
| Complexité SOAP | Moyen | Documentation JAX-WS |
| Performance insuffisante | Moyen | Tests de charge |
| Sécurité JWT | Élevé | Utilisation de librairies éprouvées |

## 10. Glossaire

- **SOA**: Service-Oriented Architecture
- **JWT**: JSON Web Token
- **REST**: Representational State Transfer
- **SOAP**: Simple Object Access Protocol
- **API Gateway**: Point d'entrée unique pour tous les services
