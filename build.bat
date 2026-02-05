@echo off
echo Building Ossy Repository Manager...
echo.

echo [1/3] Building backend...
call mvn clean install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Backend build failed!
    exit /b 1
)

echo.
echo [2/3] Building frontend...
cd ossy-web
call npm install
call npm run build
if %ERRORLEVEL% NEQ 0 (
    echo Frontend build failed!
    cd ..
    exit /b 1
)
cd ..

echo.
echo [3/3] Building Docker image...
docker build -t ossy:latest .
if %ERRORLEVEL% NEQ 0 (
    echo Docker build failed!
    exit /b 1
)

echo.
echo ========================================
echo Build completed successfully!
echo ========================================
echo.
echo To run the application:
echo   - With Docker: docker-compose up
echo   - Standalone:  java -jar ossy-app\target\ossy-app-1.0.0-SNAPSHOT.jar
echo.
echo Access at: http://localhost:8080
echo Default credentials: admin / admin
echo.
