package edu.calpoly.csc3100.smarthome.dashboard;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DashboardTopics} environment resolution and topic matching.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
class DashboardTopicsTest {

  @Test
  void defaultsAreUsedWhenEnvironmentVariablesAreMissingOrBlank() {
    assertEquals("tcp://broker.hivemq.com:1883", DashboardTopics.brokerFromEnv(Map.of()));
    assertEquals("tcp://broker.hivemq.com:1883", DashboardTopics.brokerFromEnv(Map.of("MQTT_BROKER", "   ")));
    assertEquals("smarthome", DashboardTopics.rootFromEnv(Map.of()));
    assertEquals("smarthome", DashboardTopics.rootFromEnv(Map.of("TOPIC_ROOT", "  ///  ")));
  }

  @Test
  void environmentOverridesAreTrimmedAndNormalized() {
    Map<String, String> env = Map.of(
        "MQTT_BROKER", "  tcp://localhost:1883  ",
        "TOPIC_ROOT", "  team4-home/  ");
    assertEquals("tcp://localhost:1883", DashboardTopics.brokerFromEnv(env));
    assertEquals("team4-home", DashboardTopics.rootFromEnv(env));
  }

  @Test
  void topicBuildersFollowSharedContract() {
    DashboardTopics topics = new DashboardTopics("team4/");
    assertEquals("team4", topics.root());
    assertEquals("team4/livingroom/light/set", topics.lightSet("livingroom"));
    assertEquals("team4/bedroom/light/status", topics.lightStatus("bedroom"));
    assertEquals("team4/+/light/status", topics.allLightStatus());
    assertEquals("team4/thermostat/set", topics.thermostatSet());
    assertEquals("team4/thermostat/status", topics.thermostatStatus());
  }

  @Test
  void roomFromLightStatusTopicMatchesOnlyKnownRoomStatusTopics() {
    DashboardTopics topics = new DashboardTopics("smarthome");
    assertEquals(Optional.of("livingroom"), topics.roomFromLightStatusTopic("smarthome/livingroom/light/status"));
    assertEquals(Optional.of("bedroom"), topics.roomFromLightStatusTopic("smarthome/bedroom/light/status"));
    assertEquals(Optional.of("kitchen"), topics.roomFromLightStatusTopic("smarthome/kitchen/light/status"));

    assertEquals(Optional.empty(), topics.roomFromLightStatusTopic("smarthome/garage/light/status"));
    assertEquals(Optional.empty(), topics.roomFromLightStatusTopic("smarthome/kitchen/light/set"));
    assertEquals(Optional.empty(), topics.roomFromLightStatusTopic("other/kitchen/light/status"));
    assertEquals(Optional.empty(), topics.roomFromLightStatusTopic(null));
  }
}
