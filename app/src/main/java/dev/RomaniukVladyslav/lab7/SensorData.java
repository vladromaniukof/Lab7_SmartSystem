package dev.RomaniukVladyslav.lab7;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sensor_data") // Це вказує Room створити таблицю
public class SensorData {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public double pressure;   // Тиск (-100 до +100 Pa) [cite: 369]
    public double light;      // Освітленість (0-10000 люкс) [cite: 370]
    public double humidity;   // Вологість (40-60%) [cite: 371]
    public long timestamp;    // Час запису [cite: 133]
    public boolean isSynced;  // Статус синхронізації з Firebase [cite: 143]

    public SensorData(double pressure, double light, double humidity, long timestamp) {
        this.pressure = pressure;
        this.light = light;
        this.humidity = humidity;
        this.timestamp = timestamp;
        this.isSynced = false;
    }
}