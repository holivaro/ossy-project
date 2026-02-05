#!/bin/bash

echo "Starting Ossy Repository Manager..."
echo ""

# Check if JAR exists
if [ ! -f "ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar" ]; then
    echo "JAR file not found. Building project..."
    ./build.sh
    if [ $? -ne 0 ]; then
        exit 1
    fi
fi

echo "Starting application..."
echo ""
echo "Access the application at: http://localhost:8080"
echo "Default credentials: admin / admin"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar
