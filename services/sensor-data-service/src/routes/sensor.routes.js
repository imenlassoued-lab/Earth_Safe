const express = require('express');
const router = express.Router();
const sensorController = require('../controllers/sensor.controller');

// Sensor CRUD
router.post('/', sensorController.createSensor);
router.get('/', sensorController.getAllSensors);
router.get('/:id', sensorController.getSensorById);
router.put('/:id', sensorController.updateSensor);
router.delete('/:id', sensorController.deleteSensor);

// Sensor Readings
router.post('/:id/readings', sensorController.addReading);
router.get('/:id/readings', sensorController.getReadings);

module.exports = router;
