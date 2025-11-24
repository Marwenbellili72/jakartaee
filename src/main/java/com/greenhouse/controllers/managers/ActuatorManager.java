package com.greenhouse.controllers.managers;

import com.greenhouse.controllers.repositories.ActuatorRepository;
import com.greenhouse.entities.Actuator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@ApplicationScoped
public class ActuatorManager {

    private static final Logger LOGGER = Logger.getLogger(ActuatorManager.class.getName());

    @Inject
    private ActuatorRepository actuatorRepository;

    private MqttClient mqttClient;

    public void init() {
        try {
            String broker = System.getProperty("mqtt.broker.url", "tcp://localhost:1883");
            String clientId = "actuator-controller";

            mqttClient = new MqttClient(broker, clientId, new MemoryPersistence());
            MqttConnectOptions opts = new MqttConnectOptions();
            opts.setCleanSession(true);

            mqttClient.connect(opts);

            LOGGER.info("ActuatorManager MQTT connected to: " + broker);

        } catch (Exception e) {
            LOGGER.severe("Error initializing ActuatorManager MQTT: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // CONTROL ACTUATOR
    // -------------------------------------------------------------------------
    public void controlActuator(String id, String command, Double value) {
        try {
            // Save/update actuator in database
            Actuator actuator = actuatorRepository.findById(id)
                    .orElse(new Actuator());

            actuator.setId(id);
            actuator.setLastCommand(command);
            actuator.setState(command.equalsIgnoreCase("ON") ? "ON" : "OFF");
            actuator.setValue(value != null ? value : 0);
            actuator.setTimestamp(LocalDateTime.now());

            actuatorRepository.save(actuator);

            // Publish MQTT command
            String topic = "iot/actuators/" + id + "/command";

            String payload = "{ \"id\": \"" + id + "\", " +
                    "\"command\": \"" + command + "\", " +
                    "\"value\": " + actuator.getValue() + " }";

            mqttClient.publish(topic, new MqttMessage(payload.getBytes()));

            LOGGER.info("Actuator command sent: " + payload);

        } catch (Exception e) {
            LOGGER.severe("Error controlling actuator: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
