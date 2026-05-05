package com.cleanator.robot.engine;

import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Finite state machine governing the robot's cleaning lifecycle.
 *
 * Valid transitions:
 *   IDLE       → CLEANING  (startCleaning)
 *   CLEANING   → PAUSED    (pause)
 *   CLEANING   → DOCKING   (stop / dock)
 *   PAUSED     → CLEANING  (resume)
 *   DOCKING    → CHARGING  (auto after delay)
 *   CHARGING   → IDLE      (fully charged)
 *   ANY        → ERROR     (fault)
 */
public class CleaningEngine {

    private final AtomicReference<RobotState> state =
            new AtomicReference<>(RobotState.IDLE);

    private CleaningTask currentTask;

    public String startCleaning(CleaningTask task) {
        RobotState current = state.get();
        if (current != RobotState.IDLE && current != RobotState.PAUSED) {
            return "REJECTED — robot is currently " + current;
        }
        currentTask = task;
        task.setStatus(CleaningTask.TaskStatus.IN_PROGRESS);
        state.set(RobotState.CLEANING);
        System.out.println("[CleaningEngine] CLEANING started: " + task);
        return "ACCEPTED — " + task.getTaskId();
    }

    public void stop() {
        if (state.get() == RobotState.CLEANING || state.get() == RobotState.PAUSED) {
            if (currentTask != null) currentTask.setStatus(CleaningTask.TaskStatus.ABORTED);
            state.set(RobotState.IDLE);
        }
    }

    public void dock() {
        state.set(RobotState.DOCKING);
        // Simulate async docking → charging transition
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                state.set(RobotState.CHARGING);
                System.out.println("[CleaningEngine] Robot docked and CHARGING.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "docking-thread").start();
    }

    public void pause() {
        if (state.get() == RobotState.CLEANING) {
            state.set(RobotState.PAUSED);
        }
    }

    public void resume() {
        if (state.get() == RobotState.PAUSED) {
            state.set(RobotState.CLEANING);
        }
    }

    public void fault() {
        state.set(RobotState.ERROR);
    }

    public RobotState getState() {
        return state.get();
    }

    public CleaningTask getCurrentTask() {
        return currentTask;
    }
}