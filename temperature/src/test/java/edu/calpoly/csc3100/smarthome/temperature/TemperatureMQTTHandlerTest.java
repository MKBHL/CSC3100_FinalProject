package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

class TemperatureMQTTHandlerTest {

    @Test
    void subscribesProcessesCommandAndPublishesResultingStatus() throws Exception {
        RecordingMqttClient mqtt = new RecordingMqttClient();
        ThermostatController controller = new ThermostatController(new NormalMode());
        MQTTTopics topics = new MQTTTopics("team-test/");
        TemperatureMQTTHandler handler = new TemperatureMQTTHandler(mqtt.client, controller, topics);

        handler.start();
        assertEquals("team-test/thermostat/set", mqtt.subscribedTopic);

        String command = "{\"temperature\":72.0,\"currentTemperature\":70.0,"
                + "\"mode\":\"ENERGY_SAVING\"}";
        mqtt.listener.messageArrived(
                topics.thermostatCommandTopic(),
                new MqttMessage(command.getBytes(StandardCharsets.UTF_8)));

        assertEquals("team-test/thermostat/status", mqtt.publishedTopic);
        assertEquals(
                "{\"temperature\":68.0,\"mode\":\"ENERGY_SAVING\",\"status\":\"SUCCESS\"}",
                new String(mqtt.publishedMessage.getPayload(), StandardCharsets.UTF_8));
        assertEquals(1, mqtt.publishedMessage.getQos());
        assertTrue(mqtt.publishedMessage.isRetained());

        handler.close();
        assertEquals("team-test/thermostat/set", mqtt.unsubscribedTopic);
    }

    @Test
    void rejectsInvalidCommandWithoutPublishingStatus() throws Exception {
        RecordingMqttClient mqtt = new RecordingMqttClient();
        MQTTTopics topics = new MQTTTopics("smarthome");
        TemperatureMQTTHandler handler = new TemperatureMQTTHandler(
                mqtt.client, new ThermostatController(new NormalMode()), topics);
        handler.start();

        mqtt.listener.messageArrived(
                topics.thermostatCommandTopic(),
                new MqttMessage("{".getBytes(StandardCharsets.UTF_8)));

        assertNull(mqtt.publishedMessage);
        handler.close();
    }

    private static final class RecordingMqttClient implements InvocationHandler {
        private final IMqttClient client = (IMqttClient) Proxy.newProxyInstance(
                IMqttClient.class.getClassLoader(),
                new Class<?>[] {IMqttClient.class},
                this);

        private String subscribedTopic;
        private String unsubscribedTopic;
        private String publishedTopic;
        private MqttMessage publishedMessage;
        private IMqttMessageListener listener;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "isConnected" -> true;
                case "subscribe" -> {
                    subscribedTopic = (String) args[0];
                    listener = (IMqttMessageListener) args[2];
                    yield null;
                }
                case "unsubscribe" -> {
                    unsubscribedTopic = (String) args[0];
                    yield null;
                }
                case "publish" -> {
                    publishedTopic = (String) args[0];
                    publishedMessage = (MqttMessage) args[1];
                    yield null;
                }
                case "toString" -> "RecordingMqttClient";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == args[0];
                default -> throw new UnsupportedOperationException(method.getName());
            };
        }
    }
}
