# Stage 1: Download MySQL Connector/J and Azure Identity Extensions (+ transitive deps)
# using Maven so all required JARs for passwordless Azure MySQL auth are available.
FROM maven:3.9-eclipse-temurin-17-alpine AS downloader
COPY deps-pom.xml /deps-pom.xml
RUN mvn -f /deps-pom.xml dependency:copy-dependencies \
        -DoutputDirectory=/deps \
        --no-transfer-progress

# Stage 2: Build the Open Liberty application image
FROM open-liberty:25.0.0.7-kernel-slim-java17-openj9

# Copy Liberty configuration
COPY --chown=1001:0 liberty_config/server-docker.xml /config/server.xml
COPY --chown=1001:0 liberty_config/server-docker.env /config/server.env

# Copy application
COPY --chown=1001:0 target/OpenLibertyApp.war /config/apps/

# Create directory for JDBC driver libraries
RUN mkdir -p /opt/ol/wlp/usr/shared/resources/mysql

# Copy MySQL Connector/J and Azure Identity Extensions (passwordless auth) JARs
# downloaded in Stage 1 into the Liberty shared library directory.
COPY --from=downloader --chown=1001:0 /deps/*.jar /opt/ol/wlp/usr/shared/resources/mysql/

# Configure Liberty features
RUN features.sh

# Expose ports
EXPOSE 9080 9443

# Environment variables for Open Liberty
ENV WLP_USER_DIR=/opt/ol/wlp/usr \
    SERVER_NAME=defaultServer \
    MYSQL_LIB_DIR=/opt/ol/wlp/usr/shared/resources/mysql \
    LIBERTY_SERVER_DIR=/config \
    KEYSTORE_LOCATION=/config/resources/security/key.p12 \
    # KEYSTORE_PASSWORD=REDACTED - retrieved from Azure Key Vault at runtime (secret: keystore-password)
    KEYSTORE_PASSWORD=REDACTED \
    TRUSTED_KEYSTORE_LOCATION=/config/resources/security/trust.p12 \
    # TRUSTED_KEYSTORE_PASSWORD=REDACTED - retrieved from Azure Key Vault at runtime (secret: trusted-keystore-password)
    TRUSTED_KEYSTORE_PASSWORD=REDACTED \
    LTPA_KEY_FILE_SFA=/config/resources/security/ltpa.keys \
    # LTPA_KEY_PASSWORD_SFA=REDACTED - retrieved from Azure Key Vault at runtime (secret: ltpa-key-password-sfa)
    LTPA_KEY_PASSWORD_SFA=REDACTED
