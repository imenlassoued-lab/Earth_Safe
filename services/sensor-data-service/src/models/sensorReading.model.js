const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
    const SensorReading = sequelize.define('SensorReading', {
        id: {
            type: DataTypes.BIGINT,
            primaryKey: true,
            autoIncrement: true
        },
        sensorId: {
            type: DataTypes.INTEGER,
            allowNull: false,
            field: 'sensor_id',
            references: {
                model: 'sensors',
                key: 'id'
            }
        },
        value: {
            type: DataTypes.DECIMAL(10, 2),
            allowNull: false
        },
        unit: {
            type: DataTypes.STRING(20),
            allowNull: false
        },
        metadata: {
            type: DataTypes.JSONB,
            allowNull: true
        },
        timestamp: {
            type: DataTypes.DATE,
            defaultValue: DataTypes.NOW
        }
    }, {
        tableName: 'sensor_readings',
        timestamps: false
    });

    return SensorReading;
};
