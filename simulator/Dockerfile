# Runs the device simulator. Build the jar first, from the repository root:
#   mvn -q package
#   docker build -t smarthome-simulator simulator
#   docker run --rm -e TOPIC_ROOT=smarthome smarthome-simulator
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/simulator.jar app.jar
ENV MQTT_BROKER=tcp://broker.hivemq.com:1883 \
    TOPIC_ROOT=smarthome
CMD ["java", "-jar", "app.jar"]
