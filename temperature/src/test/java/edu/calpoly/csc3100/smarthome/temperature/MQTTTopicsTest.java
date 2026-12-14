package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.Map;

class MQTTTopicsTest {

    @Test
    void defaultsTopicRootWhenEnvironmentIsMissingOrBlank() {
        assertEquals("smarthome", MQTTTopics.rootFromEnv(Map.of()));
        assertEquals("smarthome", MQTTTopics.rootFromEnv(Map.of("TOPIC_ROOT", " /// ")));
    }

    @Test
    void readsAndNormalizesEnvironmentOverride() {
        assertEquals(
                "team4-home",
                MQTTTopics.rootFromEnv(Map.of("TOPIC_ROOT", " team4-home/ ")));
    }

    @Test
    void buildsThermostatTopicsUnderConfiguredRoot() {
        MQTTTopics topics = new MQTTTopics("team4/");

        assertEquals("team4", topics.root());
        assertEquals("team4/thermostat/set", topics.thermostatCommandTopic());
        assertEquals("team4/thermostat/status", topics.thermostatStatusTopic());
    }
}
