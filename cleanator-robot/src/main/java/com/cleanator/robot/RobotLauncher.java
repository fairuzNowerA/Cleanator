package com.cleanator.robot;

import com.cleanator.core.rmi.RobotService;
import com.cleanator.robot.rmi.RobotServiceImpl;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Entry point — starts the RMI registry and publishes RobotService.
 */
public class RobotLauncher {

    public static void main(String[] args) throws Exception {
        System.setProperty("java.rmi.server.hostname", "localhost");

        RobotServiceImpl robotService = new RobotServiceImpl();
        RobotService stub = (RobotService) UnicastRemoteObject.exportObject(robotService, 0);

        Registry registry = LocateRegistry.createRegistry(RobotService.RMI_PORT);
        registry.rebind(RobotService.SERVICE_NAME, stub);

        System.out.println("🤖 Cleanator Robot Server started on RMI port " + RobotService.RMI_PORT);
        System.out.println("📡 Service registered: " + RobotService.SERVICE_NAME);
        System.out.println("Press Ctrl+C to stop.");

        Thread.currentThread().join(); // keep alive
    }
}