# Presentations

This directory contains presentation materials for the EarthSafe_SOA project.

## Files

### soutenance-finale.pptx
Final presentation slides for the project defense. This file should include:
- Project overview and objectives
- Architecture diagrams (SOA pattern)
- Technology stack details
- Service descriptions (Auth, Sensor, Analysis, Notification)
- API Gateway implementation
- Docker deployment strategy
- Demo screenshots
- Challenges and solutions
- Conclusions and future work

### demo-video.mp4
Recorded demonstration video showing:
- Project setup and deployment
- Service health checks
- User registration and authentication (JWT)
- Sensor data submission
- SOAP service analysis invocation
- Notification sending
- API Gateway routing
- Complete end-to-end scenario

## Creating the Presentation

Use the following resources from the project:
- Architecture diagrams from `documentation/specifications-techniques.md`
- Setup instructions from `documentation/manuel-utilisation.md`
- Project specifications from `documentation/cahier-des-charges.md`

## Creating the Demo Video

Recommended tools:
- OBS Studio (free, open-source)
- Camtasia
- Loom

Demo scenario:
1. Show `docker-compose up` starting all services
2. Register a new user via API Gateway
3. Login and obtain JWT token
4. Create a sensor
5. Submit sensor readings
6. Trigger analysis via SOAP endpoint
7. Show notification sent
8. Display logs and health checks

## Notes

These files are not included in the repository by default. Students should create them based on their implementation and demonstration.
