const { Sequelize } = require('sequelize');
require('dotenv').config();

const sequelize = new Sequelize({
    host: process.env.DB_HOST || 'localhost',
    port: process.env.DB_PORT || 5432,
    database: process.env.DB_NAME || 'earthsafe',
    username: process.env.DB_USER || 'earthsafe',
    password: process.env.DB_PASSWORD || 'earthsafe123',
    dialect: 'postgres',
    logging: process.env.NODE_ENV === 'development' ? console.log : false,
    pool: {
        max: 5,
        min: 0,
        acquire: 30000,
        idle: 10000
    }
});

const Sensor = require('./sensor.model')(sequelize);
const SensorReading = require('./sensorReading.model')(sequelize);

// Define associations
Sensor.hasMany(SensorReading, {
    foreignKey: 'sensorId',
    as: 'readings'
});

SensorReading.belongsTo(Sensor, {
    foreignKey: 'sensorId',
    as: 'sensor'
});

module.exports = {
    sequelize,
    Sensor,
    SensorReading
};
