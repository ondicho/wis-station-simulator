FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/Weather-Station-Simulator-0.0.1-SNAPSHOT.jar app.jar
RUN mkdir -p /app/data
VOLUME /app/data
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
