FROM openjdk:23-jdk-slim
WORKDIR /app
COPY start/target/start-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]