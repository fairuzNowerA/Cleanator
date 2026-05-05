package com.cleanator.core.rmi;

import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote interface exposed by the robot via Java RMI.
 * All methods throw RemoteException as required by the RMI contract.
 */
public interface RobotService extends Remote {

    String SERVICE_NAME = "CleanatorRobotService";
    int    RMI_PORT     = 1099;

    /** Start a new cleaning task on the robot. */
    String startCleaning(CleaningTask task) throws RemoteException;

    /** Immediately stop cleaning and hold position. */
    void stopCleaning() throws RemoteException;

    /** Navigate robot to the charging dock. */
    void returnToDock() throws RemoteException;

    /** Pause current cleaning task. */
    void pause() throws RemoteException;

    /** Resume a paused cleaning task. */
    void resume() throws RemoteException;

    /** Query the current finite-state-machine state. */
    RobotState getState() throws RemoteException;

    /** Retrieve a live sensor data snapshot. */
    SensorData getSensorData() throws RemoteException;

    /** Ping the robot — returns uptime in milliseconds. */
    long ping() throws RemoteException;
}