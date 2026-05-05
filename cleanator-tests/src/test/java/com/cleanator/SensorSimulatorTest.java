package com.cleanator;

import com.cleanator.core.model.SensorData;
import com.cleanator.robot.sensor.SensorSimulator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SensorSimulatorTest {

    @Test
    void snapshotIsNotNull() {
        SensorSimulator sim = new SensorSimulator();
        SensorData data = sim.snapshot();
        assertNotNull(data);
    }

    @Test
    void batteryStartsAt100() {
        SensorSimulator sim = new SensorSimulator();
        assertEquals(100.0, sim.snapshot().getBatteryLevel(), 0.001);
    }

    @Test
    void sensorDataUpdatesAfterTick() throws InterruptedException {
        SensorSimulator sim = new SensorSimulator();
        sim.start();
        Thread.sleep(5000);
        assertTrue(sim.snapshot().getBatteryLevel() < 100.0);
        sim.stop();
    }
}