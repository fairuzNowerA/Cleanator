package com.cleanator.robot.sensor;

import com.cleanator.core.model.SensorData;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Simulates continuous sensor readings on a background thread.
 * Battery drains over time; dust fills up; random obstacle events occur.
 */
public class SensorSimulator {

    private final AtomicReference<SensorData> latest = new AtomicReference<>();
    private final ScheduledExecutorService    scheduler;
    private final Random                      rng = new Random();

    private double battery    = 100.0;
    private double dustBin    = 0.0;
    private double posX       = 0.0;
    private double posY       = 0.0;

    public SensorSimulator() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor(
                r -> new Thread(r, "sensor-simulator"));
        latest.set(buildSnapshot());
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::tick, 0, 2, TimeUnit.SECONDS);
        System.out.println("[SensorSimulator] Started — polling every 2s");
    }

    private void tick() {
        battery  = Math.max(0, battery - (0.5 + rng.nextDouble() * 0.5));
        dustBin  = Math.min(100, dustBin + rng.nextDouble() * 2);
        posX    += (rng.nextDouble() - 0.5) * 0.3;
        posY    += (rng.nextDouble() - 0.5) * 0.3;
        latest.set(buildSnapshot());
    }

    private SensorData buildSnapshot() {
        return new SensorData(
                battery,
                dustBin,
                rng.nextDouble() < 0.08,          // 8% obstacle chance
                20.0 + rng.nextDouble() * 5.0,    // 20–25 °C
                posX,
                posY
        );
    }

    /** Thread-safe snapshot of the latest sensor values. */
    public SensorData snapshot() {
        return latest.get();
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}