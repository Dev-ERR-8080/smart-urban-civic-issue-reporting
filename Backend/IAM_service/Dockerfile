# Use a slim, production-ready JRE image to keep the container small
FROM eclipse-temurin:17-jre-alpine

# Set the working directory inside the container
WORKDIR /app

# Use a wildcard to copy whatever JAR was built by Maven
# This allows the same Dockerfile to work for any of your services
COPY target/*.jar app.jar

# The actual port will be mapped at runtime via docker-compose or -p flag
# However, we document the internal container port here
EXPOSE 8081

# Run the application with optimized memory settings for containers
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-Xmx512m", "-jar", "app.jar"]FROM ubuntu:latest
LABEL authors="reddy"

ENTRYPOINT ["top", "-b"]