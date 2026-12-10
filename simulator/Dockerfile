# Builds the runtime image for the Smart Home Device Simulator.
#
# Build the executable JAR from the repository root:
#   mvn -pl simulator -am clean package
#
# Build the Docker image:
#   docker build -t smarthome-simulator simulator
#
# Run the simulator:
#   docker run --rm --name smarthome-simulator smarthome-simulator
#
# MQTT_BROKER configures the MQTT broker connection.
# TOPIC_ROOT configures light topics.
# Thermostat topics currently require the default smarthome root.

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/simulator.jar app.jar

ENV MQTT_BROKER=tcp://broker.hivemq.com:1883 \
    TOPIC_ROOT=smarthome

CMD ["java", "-jar", "app.jar"]