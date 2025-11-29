package com.example.simulator;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.json.JSONObject;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;

public class SensorSimulator {

    private static final String QUEUE_NAME = "sensor-queue";
    private static final long TEN_MINUTES_MS = 600000;

    public static void main(String[] args) {
        try {
            Properties prop = new Properties();
            try (InputStream input = SensorSimulator.class.getClassLoader().getResourceAsStream("config.properties")) {
                if (input != null) prop.load(input);
            }

            String envDeviceId = System.getenv("DEVICE_ID");
            String envMqUrl = System.getenv("RABBITMQ_URL");
            String deviceIdString = (envDeviceId != null) ? envDeviceId : prop.getProperty("device_id");
            String mqUrl = (envMqUrl != null) ? envMqUrl : prop.getProperty("mq_url");

            if (deviceIdString == null || mqUrl == null) {
                System.err.println("Error: Configuration missing.");
                return;
            }

            UUID deviceId = UUID.fromString(deviceIdString);
            ConnectionFactory factory = new ConnectionFactory();
            factory.setUri(mqUrl);

            long simulatedTime = System.currentTimeMillis() - (System.currentTimeMillis() % 86400000);

            try (Connection connection = factory.newConnection();
                 Channel channel = connection.createChannel()) {

                channel.queueDeclare(QUEUE_NAME, true, false, false, null);
                System.out.println("Simulator Started for Device: " + deviceId);

                while (true) {
                    double measurement = generateRealisticValue(simulatedTime);

                    JSONObject json = new JSONObject();
                    json.put("timestamp", simulatedTime);
                    json.put("deviceId", deviceId.toString());
                    json.put("measurementValue", measurement);

                    String message = json.toString();
                    channel.basicPublish("", QUEUE_NAME, null, message.getBytes());
                    System.out.println(" [x] Sent at " + LocalDateTime.ofInstant(Instant.ofEpochMilli(simulatedTime), ZoneId.systemDefault()) + " : " + measurement + " kWh");

                    simulatedTime += TEN_MINUTES_MS;

                    Thread.sleep(1000);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double generateRealisticValue(long timestamp) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
        int hour = dateTime.getHour();
        Random random = new Random();
        double baseLoad;
        double noise = random.nextDouble() * 0.2;

        if (hour >= 0 && hour < 6) {
            baseLoad = 0.3;
        } else if (hour >= 6 && hour < 10) {
            baseLoad = 1.5;
        } else if (hour >= 10 && hour < 18) {
            baseLoad = 0.8;
        } else if (hour >= 18 && hour < 22) {
            baseLoad = 2.0;
        } else {
            baseLoad = 0.5;
        }

        return baseLoad + noise;
    }
}