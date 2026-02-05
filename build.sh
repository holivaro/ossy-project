#!/bin/bash

set -e

echo "Building Ossy Repository Manager..."
echo ""

echo "[1/3] Building backend..."
mvn clean install -DskipTests

echo ""
echo "[2/3] Building frontend..."
cd ossy-web
npm install
npm run build
cd ..

echo ""
echo "[3/3] Building Docker image..."
docker build -t ossy:latest .

echo ""
echo "========================================"
echo "Build completed successfully!"
echo "========================================"
echo ""
echo "To run the application:"
echo "  - With Docker: docker-compose up"
echo "  - Standalone:  java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar"
echo ""
echo "Access at: http://localhost:8080"
echo "Default credentials: admin / admin"
echo ""
