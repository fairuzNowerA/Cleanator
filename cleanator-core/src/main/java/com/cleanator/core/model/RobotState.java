package com.cleanator.core.model;

/**
 * Represents all possible states in the robot's finite state machine.
 */
public enum RobotState {
    IDLE,        // Waiting for command
    CLEANING,    // Actively cleaning
    DOCKING,     // Navigating to dock
    CHARGING,    // At dock, charging battery
    PAUSED,      // Cleaning paused (obstacle/user)
    ERROR        // Fault state
}