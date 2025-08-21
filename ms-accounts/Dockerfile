# AS <NAME> to name this stage as maven
FROM maven:3.9.4-eclipse-temurin-17 AS maven
LABEL MAINTAINER="ikevintec@gmail.com"

WORKDIR /usr/src/app
COPY . /usr/src/app
# Compile and package the application to an executable JAR
RUN mvn package -DskipTests

# For Java.
FROM eclipse-temurin:17-jre

# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

ARG JAR_FILE=ms-accounts-0.0.1-SNAPSHOT.jar

WORKDIR /app

# Copy.
COPY --from=maven /usr/src/app/target/${JAR_FILE} /app/app.jar

# Exposing port 8081
EXPOSE 8081

# Add health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

CMD ["java", "-jar", "app.jar"]
