package com.cleanator.robot.messaging;

import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;

/**
 * Publishes robot status and sensor data to ActiveMQ topics.
 *
 * Topics:
 *   robot.status  — state change events (TextMessage)
 *   robot.sensors — periodic sensor snapshots (TextMessage JSON)
 *   robot.alerts  — critical alerts: low battery, dust full, obstacle
 */
public class StatusProducer {

    private static final String BROKER_URL    = "tcp://localhost:61616";
    private static final String TOPIC_STATUS  = "robot.status";
    private static final String TOPIC_SENSORS = "robot.sensors";
    private static final String TOPIC_ALERTS  = "robot.alerts";

    private final Connection connection;
    private final Session    session;
    private final MessageProducer statusProducer;
    private final MessageProducer sensorProducer;
    private final MessageProducer alertProducer;

    public StatusProducer() throws JMSException {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
        this.connection     = factory.createConnection();
        this.session        = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        this.statusProducer = session.createProducer(session.createTopic(TOPIC_STATUS));
        this.sensorProducer = session.createProducer(session.createTopic(TOPIC_SENSORS));
        this.alertProducer  = session.createProducer(session.createTopic(TOPIC_ALERTS));
        connection.start();
        System.out.println("[StatusProducer] Connected to ActiveMQ broker: " + BROKER_URL);
    }

    public void publishStatus(RobotState state, SensorData data) {
        try {
            // State change event
            TextMessage statusMsg = session.createTextMessage(
                    String.format("{\"state\":\"%s\",\"timestamp\":\"%s\"}", state, java.time.Instant.now()));
            statusProducer.send(statusMsg);

            // Sensor snapshot
            TextMessage sensorMsg = session.createTextMessage(toJson(data));
            sensorProducer.send(sensorMsg);

            // Critical alerts
            checkAndAlert(data);

        } catch (JMSException e) {
            System.err.println("[StatusProducer] Failed to publish: " + e.getMessage());
        }
    }

    private void checkAndAlert(SensorData data) throws JMSException {
        if (data.getBatteryLevel() < 15.0) {
            alertProducer.send(session.createTextMessage(
                    "{\"alert\":\"LOW_BATTERY\",\"value\":" + data.getBatteryLevel() + "}"));
        }
        if (data.getDustBinCapacity() > 90.0) {
            alertProducer.send(session.createTextMessage(
                    "{\"alert\":\"DUSTBIN_FULL\",\"value\":" + data.getDustBinCapacity() + "}"));
        }
        if (data.isObstacleDetected()) {
            alertProducer.send(session.createTextMessage("{\"alert\":\"OBSTACLE_DETECTED\"}"));
        }
    }

    private String toJson(SensorData d) {
        return String.format(
            "{\"battery\":%.2f,\"dust\":%.2f,\"obstacle\":%b,\"temp\":%.2f,\"x\":%.4f,\"y\":%.4f,\"ts\":\"%s\"}",
            d.getBatteryLevel(), d.getDustBinCapacity(), d.isObstacleDetected(),
            d.getTemperature(), d.getXPosition(), d.getYPosition(), d.getTimestamp());
    }

    public void close() throws JMSException {
        session.close();
        connection.close();
    }
}