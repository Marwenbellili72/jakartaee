package com.greenhouse.controllers.managers;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import com.greenhouse.entities.Sensor;
import com.greenhouse.entities.Actuator;
import com.greenhouse.controllers.repositories.SensorRepository;
import com.greenhouse.controllers.repositories.ActuatorRepository;

import javax.net.ssl.SSLSocketFactory;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.Optional;

@Singleton
@Startup
public class MqttManager {

    @Inject
    private SensorRepository sensorRepository;

    @Inject
    private ActuatorRepository actuatorRepository;

    private static final Config config = ConfigProvider.getConfig();

    private final String uri = config.getValue("mqtt.uri", String.class);
    private final String username = config.getValue("mqtt.username", String.class);
    private final String password = config.getValue("mqtt.password", String.class);

    private MqttClient client;

    @PostConstruct
    public void start() {
        try {
            System.out.println("🔌 Connecting to MQTT broker: " + uri);

            client = new MqttClient(uri, MqttClient.generateClientId(), new MemoryPersistence());

            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);

            if (uri.startsWith("ssl://")) {
                options.setUserName(username);
                options.setPassword(password.toCharArray());
                options.setSocketFactory(SSLSocketFactory.getDefault());
            }

            client.connect(options);
            System.out.println("✅ Connected to MQTT broker");

            // Topics
            String sensorTopic = "iot/sensors/#";
            String actuatorTopic = "iot/actuators/#";

            client.subscribe(sensorTopic);
            client.subscribe(actuatorTopic);

            System.out.println("📡 Subscribed to sensors: " + sensorTopic);
            System.out.println("📡 Subscribed to actuators: " + actuatorTopic);

            client.setCallback(new MqttCallback() {

                @Override
                public void connectionLost(Throwable cause) {
                    System.err.println("⚠️ MQTT Connection lost: " + cause.getMessage());
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String payload = new String(message.getPayload());
                    System.out.println("📥 Message received:");
                    System.out.println("  Topic: " + topic);
                    System.out.println("  Payload: " + payload);

                    try (JsonReader reader = Json.createReader(new StringReader(payload))) {
                        JsonObject json = reader.readObject();

                        if (topic.startsWith("iot/sensors/")) {
                            handleSensorMessage(json);
                        } else if (topic.startsWith("iot/actuators/")) {
                            handleActuatorMessage(json);
                        } else {
                            System.err.println("⚠️ Unknown topic: " + topic);
                        }

                    } catch (Exception e) {
                        System.err.println("❌ Error parsing JSON: " + e.getMessage());
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    System.out.println("📬 Delivery complete");
                }
            });

        } catch (Exception e) {
            System.err.println("❌ Failed to initialize MQTT: " + e.getMessage());
        }
    }

    private void handleSensorMessage(JsonObject json) {
        try {
            String sensorId = json.getString("sensorId");
            String type = json.getString("type");
            double value = json.getJsonNumber("value").doubleValue();

            LocalDateTime now = LocalDateTime.now();

            Optional<Sensor> existing = sensorRepository.findById(sensorId);

            Sensor sensor;
            if (existing.isPresent()) {
                sensor = existing.get();
                sensor.setValue(value);
                sensor.setMeasurementTime(now);
                sensor.setStatus("active");
            } else {
                sensor = new Sensor(type, value, now, "active");
                sensor.setId(sensorId);
            }

            sensorRepository.save(sensor);
            System.out.println("💾 Sensor saved: " + sensor);

        } catch (Exception e) {
            System.err.println("❌ Error handling sensor: " + e.getMessage());
        }
    }

    private void handleActuatorMessage(JsonObject json) {
        try {
            String actuatorId = json.getString("actuatorId");
            String type = json.getString("type");
            String state = json.getString("state");
            double value = json.getJsonNumber("value").doubleValue();
            String lastCommand = json.getString("lastCommand", null);
            LocalDateTime now = LocalDateTime.now();

            Optional<Actuator> existing = actuatorRepository.findById(actuatorId);

            Actuator actuator;
            if (existing.isPresent()) {
                actuator = existing.get();
                actuator.setState(state);
                actuator.setValue(value);
                actuator.setLastCommand(lastCommand);
                actuator.setTimestamp(now);
            } else {
                actuator = new Actuator(actuatorId, type, state, value, lastCommand, now);
            }

            actuatorRepository.save(actuator);
            System.out.println("💾 Actuator saved: " + actuator);

        } catch (Exception e) {
            System.err.println("❌ Error handling actuator: " + e.getMessage());
        }
    }

    // Méthode pour publier sur MQTT
    public void sendMessage(String topic, String msg) throws MqttException {
        if (client == null || !client.isConnected()) {
            System.err.println("❌ MQTT client is not connected!");
            return;
        }
        MqttMessage message = new MqttMessage(msg.getBytes());
        client.publish(topic, message);
        System.out.println("📤 Message sent to " + topic + ": " + msg);
    }
}
