package dev.RomaniukVladyslav.lab7;

import java.util.Random;

public class SensorEmulator {
    private Random random = new Random();

    // Початкові значення [cite: 369-371]
    private double currentPressure = 10.0;
    private double currentLight = 600.0;
    private double currentHumidity = 50.0;

    // Стан пристроїв (Емулятор керування) [cite: 136, 158-161]
    public int fanPower = 0;        // 0-3 [cite: 377]
    public int lightBrightness = 1; // 1-3 [cite: 378]
    public boolean humRegulator = false; // вкл/викл [cite: 379]

    public SensorData generateNext() {
        // Логіка: якщо вентилятор потужний, тиск зростає, якщо лампи яскраві - світло [cite: 130]
        currentPressure += (fanPower * 2) + (random.nextDouble() - 0.5) * 4;
        currentLight += (lightBrightness * 200) + (random.nextDouble() - 0.5) * 50;
        currentHumidity += (humRegulator ? -1 : 1) * (random.nextDouble() * 0.5);

        // Межі за варіантом [cite: 369-371]
        currentPressure = Math.max(-100, Math.min(100, currentPressure));
        currentLight = Math.max(0, Math.min(10000, currentLight));
        currentHumidity = Math.max(30, Math.min(70, currentHumidity));

        return new SensorData(currentPressure, currentLight, currentHumidity, System.currentTimeMillis());
    }
}