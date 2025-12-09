const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
    const Sensor = sequelize.define('Sensor', {
        id: {
            type: DataTypes.INTEGER,
            primaryKey: true,
            autoIncrement: true
        },
        name: {
            type: DataTypes.STRING(100),
            allowNull: false
        },
        type: {
            type: DataTypes.STRING(50),
            allowNull: false
        },
        location: {
            type: DataTypes.STRING(200),
            allowNull: true
        },
        status: {
            type: DataTypes.STRING(20),
            defaultValue: 'active'
        }
    }, {
        tableName: 'sensors',
        timestamps: true,
        createdAt: 'created_at',
        updatedAt: false
    });

    return Sensor;
};
