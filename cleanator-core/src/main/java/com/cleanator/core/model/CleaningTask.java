package com.cleanator.core.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a cleaning task dispatched to the robot.
 * Serializable for Java RMI transport.
 */
public class CleaningTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String taskId;
    private final String zone;
    private final CleaningMode mode;
    private final Instant createdAt;
    private TaskStatus status;

    public enum CleaningMode { STANDARD, DEEP, SPOT, QUIET }
    public enum TaskStatus   { PENDING, IN_PROGRESS, COMPLETED, ABORTED }

    public CleaningTask(String zone, CleaningMode mode) {
        this.taskId    = UUID.randomUUID().toString();
        this.zone      = zone;
        this.mode      = mode;
        this.createdAt = Instant.now();
        this.status    = TaskStatus.PENDING;
    }

    public String getTaskId()       { return taskId; }
    public String getZone()         { return zone; }
    public CleaningMode getMode()   { return mode; }
    public Instant getCreatedAt()   { return createdAt; }
    public TaskStatus getStatus()   { return status; }
    public void setStatus(TaskStatus s) { this.status = s; }

    @Override
    public String toString() {
        return String.format("CleaningTask[id=%s, zone=%s, mode=%s, status=%s]",
                taskId, zone, mode, status);
    }
}