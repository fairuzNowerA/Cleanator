package com.cleanator.controller.messaging;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;

/**
 * Subscribes to all ActiveMQ robot topics and logs incoming messages.
 * Uses an async MessageListener — non-blocking.
 */
public class StatusConsumer {

    private static final String BROKER_URL = "tcp://localhost:61616";

    private Connection connection;
    private Session    session;

    public void startListening() throws JMSException {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
        this.connection = factory.createConnection();
        this.session    = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        subscribe("robot.status",  "[STATUS ] ");
        subscribe("robot.sensors", "[SENSORS] ");
        subscribe("robot.alerts",  "[⚠ ALERT ] ");

        connection.start();
        System.out.println("[StatusConsumer] Subscribed to robot topics on " + BROKER_URL);
    }

    private void subscribe(String topicName, String prefix) throws JMSException {
        Topic topic    = session.createTopic(topicName);
        MessageConsumer consumer = session.createConsumer(topic);
        consumer.setMessageListener(msg -> {
            try {
                if (msg instanceof TextMessage txt) {
                    System.out.println(prefix + txt.getText());
                }
            } catch (JMSException e) {
                System.err.println("[StatusConsumer] Error reading message: " + e.getMessage());
            }
        });
    }

    public void stop() throws JMSException {
        session.close();
        connection.close();
    }
}