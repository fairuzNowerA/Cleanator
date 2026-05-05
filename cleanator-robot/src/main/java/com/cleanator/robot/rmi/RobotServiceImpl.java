package com.cleanator.robot.rmi;

import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;
import com.cleanator.core.rmi.RobotService;
import com.cleanator.robot.engine.CleaningEngine;
import com.cleanator.robot.messaging.StatusProducer;
import com.cleanator.robot.sensor.SensorSimulator;

import java.rmi.RemoteException;

/**
 * Concrete implementation of the RMI-exposed RobotService.
 * Delegates logic to the CleaningEngine and SensorSimulator,
 * and publishes state changes to ActiveMQ via StatusProducer.
 */
public class RobotServiceImpl implements RobotService {

    private final CleaningEngine   engine;
    private final SensorSimulator  sensors;
    private final StatusProducer   producer;
    private final long             startTime;

    public RobotServiceImpl() throws Exception {
        this.engine    = new CleaningEngine();
        this.sensors   = new SensorSimulator();
        this.producer  = new StatusProducer();
        this.startTime = System.currentTimeMillis();
        sensors.start();
        System.out.println("[RobotService] Initialised — state: " + engine.getState());
    }

    @Override
    public String startCleaning(CleaningTask task) throws RemoteException {
        System.out.println("[RobotService] startCleaning() → " + task);
        String result = engine.startCleaning(task);
        producer.publishStatus(engine.getState(), sensors.snapshot());
        return result;
    }

    @Override
    public void stopCleaning() throws RemoteException {
        System.out.println("[RobotService] stopCleaning()");
        engine.stop();
        producer.publishStatus(engine.getState(), sensors.snapshot());
    }

    @Override
    public void returnToDock() throws RemoteException {
        System.out.println("[RobotService] returnToDock()");
        engine.dock();
        producer.publishStatus(engine.getState(), sensors.snapshot());
    }

    @Override
    public void pause() throws RemoteException {
        System.out.println("[RobotService] pause()");
        engine.pause();
        producer.publishStatus(engine.getState(), sensors.snapshot());
    }

    @Override
    public void resume() throws RemoteException {
        System.out.println("[RobotService] resume()");
        engine.resume();
        producer.publishStatus(engine.getState(), sensors.snapshot());
    }

    @Override
    public RobotState getState() throws RemoteException {
        return engine.getState();
    }

    @Override
    public SensorData getSensorData() throws RemoteException {
        return sensors.snapshot();
    }

    @Override
    public long ping() throws RemoteException {
        return System.currentTimeMillis() - startTime;
    }
}