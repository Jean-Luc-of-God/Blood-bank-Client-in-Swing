package messaging;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;

public class OTPReceiver {
    private final String url = "tcp://localhost:61616";

    /**
     * Fetch the latest OTP for the given username from the queue.
     * Waits up to 5 seconds and ignores messages not matching the username.
     */
    public String fetchOTP(String username) {
        Connection connection = null;
        try {
            ConnectionFactory factory = new ActiveMQConnectionFactory(url);
            connection = factory.createConnection();
            connection.start();

            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Destination destination = session.createQueue("OTP_QUEUE");

            MessageConsumer consumer = session.createConsumer(destination);

            long timeout = 5000; // 5 seconds max wait
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < timeout) {
                Message message = consumer.receive(1000); // wait 1 second each time
                if (message == null) continue;

                if (message instanceof TextMessage) {
                    String text = ((TextMessage) message).getText();
                    String[] parts = text.split(":");
                    if (parts.length == 2 && parts[0].equals(username)) {
                        return parts[1]; // Return OTP immediately
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (connection != null) {
                try { connection.close(); } catch (Exception ignored) {}
            }
        }
        return null; // OTP not found within timeout
    }
}
