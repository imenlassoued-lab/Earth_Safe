const { Sensor, SensorReading } = require('../models');
const { Op } = require('sequelize');
const Joi = require('joi');

// Validation schemas
const sensorSchema = Joi.object({
    name: Joi.string().min(3).max(100).required(),
    type: Joi.string().min(3).max(50).required(),
    location: Joi.string().max(200).optional()
});

const readingSchema = Joi.object({
    value: Joi.number().required(),
    unit: Joi.string().min(1).max(20).required(),
    metadata: Joi.object().optional()
});

// Create sensor
exports.createSensor = async (req, res) => {
    try {
        const { error } = sensorSchema.validate(req.body);
        if (error) {
            return res.status(400).json({ error: error.details[0].message });
        }

        const sensor = await Sensor.create(req.body);
        res.status(201).json(sensor);
    } catch (err) {
        res.status(500).json({ error: 'Failed to create sensor', message: err.message });
    }
};

// Get all sensors
exports.getAllSensors = async (req, res) => {
    try {
        const { type, status } = req.query;
        const where = {};

        if (type) where.type = type;
        if (status) where.status = status;

        const sensors = await Sensor.findAll({ where });
        res.json(sensors);
    } catch (err) {
        res.status(500).json({ error: 'Failed to fetch sensors', message: err.message });
    }
};

// Get sensor by ID
exports.getSensorById = async (req, res) => {
    try {
        const sensor = await Sensor.findByPk(req.params.id);
        if (!sensor) {
            return res.status(404).json({ error: 'Sensor not found' });
        }
        res.json(sensor);
    } catch (err) {
        res.status(500).json({ error: 'Failed to fetch sensor', message: err.message });
    }
};

// Update sensor
exports.updateSensor = async (req, res) => {
    try {
        const sensor = await Sensor.findByPk(req.params.id);
        if (!sensor) {
            return res.status(404).json({ error: 'Sensor not found' });
        }

        await sensor.update(req.body);
        res.json(sensor);
    } catch (err) {
        res.status(500).json({ error: 'Failed to update sensor', message: err.message });
    }
};

// Delete sensor
exports.deleteSensor = async (req, res) => {
    try {
        const sensor = await Sensor.findByPk(req.params.id);
        if (!sensor) {
            return res.status(404).json({ error: 'Sensor not found' });
        }

        await sensor.destroy();
        res.json({ message: 'Sensor deleted successfully' });
    } catch (err) {
        res.status(500).json({ error: 'Failed to delete sensor', message: err.message });
    }
};

// Add reading
exports.addReading = async (req, res) => {
    try {
        const { error } = readingSchema.validate(req.body);
        if (error) {
            return res.status(400).json({ error: error.details[0].message });
        }

        const sensor = await Sensor.findByPk(req.params.id);
        if (!sensor) {
            return res.status(404).json({ error: 'Sensor not found' });
        }

        const reading = await SensorReading.create({
            sensorId: req.params.id,
            ...req.body
        });

        res.status(201).json(reading);
    } catch (err) {
        res.status(500).json({ error: 'Failed to add reading', message: err.message });
    }
};

// Get readings
exports.getReadings = async (req, res) => {
    try {
        const { start, end, limit = 100 } = req.query;
        const where = { sensorId: req.params.id };

        if (start || end) {
            where.timestamp = {};
            if (start) where.timestamp[Op.gte] = new Date(start);
            if (end) where.timestamp[Op.lte] = new Date(end);
        }

        const readings = await SensorReading.findAll({
            where,
            limit: parseInt(limit),
            order: [['timestamp', 'DESC']]
        });

        const total = await SensorReading.count({ where: { sensorId: req.params.id } });

        res.json({
            sensorId: parseInt(req.params.id),
            readings,
            total
        });
    } catch (err) {
        res.status(500).json({ error: 'Failed to fetch readings', message: err.message });
    }
};
