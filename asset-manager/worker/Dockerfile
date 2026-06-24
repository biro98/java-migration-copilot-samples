# syntax=docker/dockerfile:1

# ---- Build stage ----
# Microsoft Build of OpenJDK 25 on Azure Linux 3.0 for a reproducible enterprise build.
FROM mcr.microsoft.com/openjdk/jdk:25-azurelinux AS build

# The Azure Linux image does not ship tar, which the Maven wrapper needs to
# extract the Maven distribution. Install it (and clean the cache afterwards).
RUN tdnf install -y tar && tdnf clean all

WORKDIR /workspace

# Copy the Maven wrapper and all POMs first so dependency resolution is cached
# independently of source changes. Both module POMs are required because the
# parent reactor references them.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY web/pom.xml web/pom.xml
COPY worker/pom.xml worker/pom.xml

RUN chmod +x mvnw && ./mvnw -B -pl worker -am dependency:go-offline -DskipTests

# Copy the worker module sources and build the executable Spring Boot jar.
COPY worker/src worker/src
RUN ./mvnw -B -pl worker -am clean package -DskipTests

# ---- Runtime stage ----
# Distroless runtime image: minimal attack surface, ships a non-root 'app' user.
FROM mcr.microsoft.com/openjdk/jdk:25-distroless AS runtime

WORKDIR /app

# Copy the built Spring Boot fat jar from the build stage.
COPY --from=build /workspace/worker/target/*.jar app.jar

# Run as the pre-created non-root user.
USER app

# Actuator health endpoints are served on 8080.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
