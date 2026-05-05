package com.cleanator;

import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.robot.engine.CleaningEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RobotEngineTest {

    private CleaningEngine engine;

    @BeforeEach
    void setUp() { engine = new CleaningEngine(); }

    @Test
    void initialStateIsIdle() {
        assertEquals(RobotState.IDLE, engine.getState());
    }

    @Test
    void startCleaningTransitionsToCleaningState() {
        engine.startCleaning(new CleaningTask("ZONE_A", CleaningTask.CleaningMode.STANDARD));
        assertEquals(RobotState.CLEANING, engine.getState());
    }

    @Test
    void pauseWhileCleaningTransitionsToPaused() {
        engine.startCleaning(new CleaningTask("ZONE_B", CleaningTask.CleaningMode.DEEP));
        engine.pause();
        assertEquals(RobotState.PAUSED, engine.getState());
    }

    @Test
    void resumeFromPausedTransitionsToClean() {
        engine.startCleaning(new CleaningTask("ZONE_C", CleaningTask.CleaningMode.SPOT));
        engine.pause();
        engine.resume();
        assertEquals(RobotState.CLEANING, engine.getState());
    }

    @Test
    void stopFromCleaningTransitionsToIdle() {
        engine.startCleaning(new CleaningTask("ZONE_D", CleaningTask.CleaningMode.QUIET));
        engine.stop();
        assertEquals(RobotState.IDLE, engine.getState());
    }

    @Test
    void startCleaningWhileCleaningIsRejected() {
        engine.startCleaning(new CleaningTask("ZONE_A", CleaningTask.CleaningMode.STANDARD));
        String result = engine.startCleaning(new CleaningTask("ZONE_B", CleaningTask.CleaningMode.DEEP));
        assertTrue(result.startsWith("REJECTED"));
    }

    @Test
    void dockTransitionsToDocking() throws InterruptedException {
        engine.dock();
        assertEquals(RobotState.DOCKING, engine.getState());
        Thread.sleep(3500);
        assertEquals(RobotState.CHARGING, engine.getState());
    }
}