package com.cleanator.controller;

import com.cleanator.controller.messaging.StatusConsumer;
import com.cleanator.controller.rmi.RobotClient;
import com.cleanator.core.model.CleaningTask;

import java.util.Scanner;

/**
 * Interactive CLI controller — connects via RMI and listens on ActiveMQ.
 */
public class ControllerLauncher {

    public static void main(String[] args) throws Exception {
        RobotClient    client   = new RobotClient();
        StatusConsumer consumer = new StatusConsumer();
        consumer.startListening();

        System.out.println("\n🎮 Cleanator Controller Ready");
        System.out.println("Commands: start | stop | dock | pause | resume | status | sensors | quit\n");

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String cmd = scanner.nextLine().trim().toLowerCase();
            switch (cmd) {
                case "start"   -> System.out.println(client.startCleaning(
                        new CleaningTask("ZONE_A", CleaningTask.CleaningMode.STANDARD)));
                case "stop"    -> { client.stopCleaning();  System.out.println("Stopped."); }
                case "dock"    -> { client.returnToDock();  System.out.println("Returning to dock."); }
                case "pause"   -> { client.pause();         System.out.println("Paused."); }
                case "resume"  -> { client.resume();        System.out.println("Resumed."); }
                case "status"  -> System.out.println("State: " + client.getState());
                case "sensors" -> System.out.println(client.getSensorData());
                case "quit"    -> { consumer.stop(); System.exit(0); }
                default        -> System.out.println("Unknown command: " + cmd);
            }
        }
    }
}