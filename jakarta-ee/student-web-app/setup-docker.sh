#!/bin/bash

# Setup script for Docker environment

echo "Setting up Docker environment for Student Web App..."

# Create mysql-connector directory if it doesn't exist
mkdir -p mysql-connector

# Create compile-lib directory if it doesn't exist
mkdir -p compile-lib

# Download compile-time dependencies if not present
if [ ! -f "compile-lib/servlet-api.jar" ]; then
    echo "Downloading Servlet API..."
    curl -L -o compile-lib/servlet-api.jar \
        https://repo1.maven.org/maven2/javax/servlet/javax.servlet-api/4.0.1/javax.servlet-api-4.0.1.jar

    if [ $? -eq 0 ]; then
        echo "Servlet API downloaded successfully"
    else
        echo "Failed to download Servlet API"
    fi
fi

if [ ! -f "compile-lib/javamail-api.jar" ]; then
    echo "Downloading JavaMail API..."
    curl -L -o compile-lib/javamail-api.jar \
        https://repo1.maven.org/maven2/javax/mail/javax.mail-api/1.6.2/javax.mail-api-1.6.2.jar

    if [ $? -eq 0 ]; then
        echo "JavaMail API downloaded successfully"
    else
        echo "Failed to download JavaMail API"
    fi
fi

# Download MySQL Connector/J and Azure Identity Extensions (passwordless Azure MySQL auth)
# via Maven so all transitive runtime dependencies are included automatically.
echo "Downloading MySQL Connector/J and Azure Identity Extensions (passwordless Azure MySQL auth)..."
mvn -f deps-pom.xml dependency:copy-dependencies \
    -DoutputDirectory=mysql-connector \
    --no-transfer-progress

if [ $? -eq 0 ]; then
    echo "JDBC libraries downloaded successfully to mysql-connector/"
else
    echo "Failed to download JDBC libraries. Ensure Maven is installed and on PATH."
    echo "Alternatively, manually place the following JARs in mysql-connector/:"
    echo "  - mysql-connector-j-8.0.33.jar"
    echo "  - azure-identity-extensions-1.2.2.jar and all transitive runtime dependencies"
    exit 1
fi

# Build the application
echo "Building application..."
ant clean war

if [ $? -eq 0 ]; then
    echo "Application built successfully"
    echo ""
    echo "Before starting, configure Azure MySQL connection by creating a .env file or"
    echo "exporting the following environment variables:"
    echo "  MYSQL_SERVER=<your-azure-mysql-server-name>"
    echo "  MYSQL_PORT=3306"
    echo "  MYSQL_DATABASE=studentdb"
    echo "  MANAGED_IDENTITY_NAME=<your-managed-identity-login-name>"
    echo "  MANAGED_IDENTITY_CLIENT_ID=<your-managed-identity-client-id>"
    echo ""
    echo "Ready to run with Docker!"
    echo "Use: docker-compose up --build"
    echo ""
    echo "Once running, access the application at:"
    echo "- Student: http://localhost:9080/"
else
    echo "Failed to build application"
    exit 1
fi
