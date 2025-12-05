# Multi-stage Dockerfile for KTU Voting Spring Boot app
# Build stage: build the fat JAR using Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy only the files needed for dependency resolution first to leverage Docker layer caching
COPY pom.xml .
COPY src ./src

# Build the application (skip tests to speed up local image builds)
RUN mvn -B -DskipTests package

# Runtime stage: use a slim Temurin JRE image
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Create non-root user
RUN groupadd --gid 1000 app || true && useradd --uid 1000 --gid 1000 --create-home --shell /bin/sh app || true

# Copy the packaged jar from the build stage (wildcard to handle versioned jar names)
ARG JAR_FILE=target/*.jar
COPY --from=build /app/${JAR_FILE} /app/app.jar

# Expose the default Spring Boot port (change if your app uses a different port)
EXPOSE 8080

# Allow runtime tuning via JAVA_OPTS environment variable
ENV JAVA_OPTS="-XX:+UseG1GC -Xms256m -Xmx512m -Djava.security.egd=file:/dev/./urandom"

# Run as non-root user
USER app

# Healthcheck using actuator
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
