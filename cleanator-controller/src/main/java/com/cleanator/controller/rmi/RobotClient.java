package com.cleanator.controller.rmi;

import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;
import com.cleanator.core.rmi.RobotService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI client stub — looks up the remote RobotService and delegates commands.
 */
public class RobotClient {

    private final RobotService robotService;

    public RobotClient() throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", RobotService.RMI_PORT);
        this.robotService = (RobotService) registry.lookup(RobotService.SERVICE_NAME);
        System.out.println("[RobotClient] Connected to robot. Uptime: " + robotService.ping() + "ms");
    }

    public String startCleaning(CleaningTask task) throws Exception {
        return robotService.startCleaning(task);
    }

    public void stopCleaning()  throws Exception { robotService.stopCleaning(); }
    public void returnToDock()  throws Exception { robotService.returnToDock(); }
    public void pause()         throws Exception { robotService.pause(); }
    public void resume()        throws Exception { robotService.resume(); }
    public RobotState getState() throws Exception { return robotService.getState(); }
    public SensorData getSensorData() throws Exception { return robotService.getSensorData(); }
}