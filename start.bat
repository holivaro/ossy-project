@echo off
echo Starting Ossy Repository Manager...
echo.

REM Check if JAR exists
if not exist "ossy-app\target\ossy-app-1.0.0-SNAPSHOT.jar" (
    echo JAR file not found. Building project...
    call build.bat
    if %ERRORLEVEL% NEQ 0 exit /b 1
)

echo Starting application...
echo.
echo Access the application at: http://localhost:8080
echo Default credentials: admin / admin
echo.
echo Press Ctrl+C to stop the application
echo.

java -jar ossy-app\target\ossy-app-1.0.0-SNAPSHOT.jar
