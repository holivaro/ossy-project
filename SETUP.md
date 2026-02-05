# Ossy Setup Guide

This guide will help you get Ossy up and running in minutes.

## Prerequisites

Before you begin, ensure you have:

- ✅ Java 21 or higher ([Download](https://adoptium.net/))
- ✅ Maven 3.9+ ([Download](https://maven.apache.org/download.cgi))
- ✅ Docker & Docker Compose (optional, [Download](https://www.docker.com/))
- ✅ Node.js 18+ (optional, for frontend development, [Download](https://nodejs.org/))

### Verify Installation

```bash
# Check Java version
java -version
# Should show: openjdk version "21.x.x"

# Check Maven version
mvn -version
# Should show: Apache Maven 3.9.x

# Check Docker version (optional)
docker --version
docker-compose --version
```

## Quick Start (3 Options)

### Option 1: Docker Compose (Easiest) ⭐

Perfect for trying out Ossy quickly.

```bash
# 1. Clone the repository
git clone https://github.com/ossy/ossy.git
cd ossy

# 2. Start with Docker Compose
docker-compose up

# 3. Access the application
# Open http://localhost:8080 in your browser
# Login with: admin / admin
```

That's it! Ossy is now running with PostgreSQL and Redis.

### Option 2: Pre-built Scripts

Use the provided build scripts.

**Windows:**
```cmd
# Build the project
build.bat

# Start the application
start.bat
```

**Linux/Mac:**
```bash
# Make scripts executable
chmod +x build.sh start.sh

# Build the project
./build.sh

# Start the application
./start.sh
```

### Option 3: Manual Build

Build and run manually for more control.

```bash
# 1. Clone the repository
git clone https://github.com/ossy/ossy.git
cd ossy

# 2. Build the backend
mvn clean install

# 3. Run the application
java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar

# 4. Access at http://localhost:8080
```

## First Login

1. Open http://localhost:8080 in your browser
2. Login with default credentials:
   - **Username:** `admin`
   - **Password:** `admin`
3. ⚠️ **Important:** Change the password after first login!

## Verify Installation

### Check Health

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### List Repositories

```bash
curl http://localhost:8080/api/repositories \
  -H "Authorization: Bearer <your-token>"
```

You should see 4 default repositories:
- maven-central-proxy
- maven-releases
- npmjs-proxy
- npm-releases

## Configure Maven

### Step 1: Edit Maven Settings

Edit `~/.m2/settings.xml` (create if it doesn't exist):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">
  
  <servers>
    <server>
      <id>ossy</id>
      <username>admin</username>
      <password>admin</password>
    </server>
  </servers>
  
  <mirrors>
    <mirror>
      <id>ossy</id>
      <mirrorOf>central</mirrorOf>
      <url>http://localhost:8080/repository/maven-central-proxy</url>
    </mirror>
  </mirrors>
</settings>
```

### Step 2: Test Maven

```bash
# Create a test project
mvn archetype:generate -DgroupId=com.example -DartifactId=test-app \
  -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false

cd test-app

# Build (will download from Ossy)
mvn clean package
```

Check the Ossy web UI - you should see cached artifacts!

## Configure NPM

### Step 1: Set Registry

```bash
npm config set registry http://localhost:8080/npm/npmjs-proxy/
```

### Step 2: Login

```bash
npm login --registry=http://localhost:8080/npm/npmjs-proxy/
# Username: admin
# Password: admin
# Email: admin@ossy.io
```

### Step 3: Test NPM

```bash
# Install a package
npm install express

# Check Ossy web UI for cached packages
```

## Production Setup

### 1. Use PostgreSQL

Edit `ossy-app/src/main/resources/application-prod.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ossy
    username: ossy
    password: your-secure-password
```

Create database:
```sql
CREATE DATABASE ossy;
CREATE USER ossy WITH PASSWORD 'your-secure-password';
GRANT ALL PRIVILEGES ON DATABASE ossy TO ossy;
```

### 2. Configure Storage

**For S3:**
```yaml
ossy:
  storage:
    type: s3
    s3:
      bucket-name: my-ossy-bucket
      region: us-east-1
```

Set AWS credentials:
```bash
export AWS_ACCESS_KEY_ID=your-access-key
export AWS_SECRET_ACCESS_KEY=your-secret-key
```

**For Filesystem:**
```yaml
ossy:
  storage:
    type: filesystem
    filesystem:
      base-path: /var/lib/ossy
```

Create directory:
```bash
sudo mkdir -p /var/lib/ossy
sudo chown ossy:ossy /var/lib/ossy
```

### 3. Set JWT Secret

```bash
export JWT_SECRET=$(openssl rand -base64 32)
```

Or in `application-prod.yml`:
```yaml
ossy:
  security:
    jwt:
      secret: your-very-long-secret-key-at-least-256-bits
```

### 4. Enable HTTPS

Use a reverse proxy (Nginx/Apache) or configure in application:

```yaml
server:
  port: 8443
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: changeit
    key-store-type: PKCS12
```

### 5. Run with Production Profile

```bash
java -jar ossy-app.jar --spring.profiles.active=prod
```

## Troubleshooting

### Port 8080 Already in Use

**Windows:**
```cmd
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Linux/Mac:**
```bash
lsof -i :8080
kill -9 <PID>
```

Or change the port:
```bash
java -jar ossy-app.jar --server.port=8081
```

### Database Connection Failed

Check PostgreSQL is running:
```bash
# Linux
sudo systemctl status postgresql

# Mac
brew services list

# Docker
docker ps | grep postgres
```

Test connection:
```bash
psql -U ossy -d ossy -h localhost
```

### Out of Memory

Increase JVM heap:
```bash
java -Xms1g -Xmx4g -jar ossy-app.jar
```

### Cannot Download Artifacts

Check network connectivity:
```bash
curl https://repo.maven.apache.org/maven2/
curl https://registry.npmjs.org/
```

Check Ossy logs:
```bash
tail -f logs/ossy.log
```

### Web UI Not Loading

1. Check backend is running: `curl http://localhost:8080/actuator/health`
2. Clear browser cache
3. Check browser console for errors
4. Verify frontend was built: `ls ossy-app/src/main/resources/static/`

## Advanced Configuration

### Enable Redis Caching

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
  cache:
    type: redis
```

### Configure Logging

```yaml
logging:
  level:
    io.ossy: DEBUG
    org.springframework.web: INFO
  file:
    name: logs/ossy.log
```

### Customize Repository

```bash
curl -X POST http://localhost:8080/api/repositories \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "my-custom-repo",
    "type": "MAVEN_HOSTED",
    "enabled": true
  }'
```

## Next Steps

1. ✅ Change default admin password
2. ✅ Configure your build tools (Maven/NPM)
3. ✅ Set up production database
4. ✅ Configure storage backend
5. ✅ Enable HTTPS
6. ✅ Set up monitoring
7. ✅ Configure backups

## Getting Help

- 📖 [Full Documentation](docs/)
- 🐛 [Report Issues](https://github.com/ossy/ossy/issues)
- 💬 [Discussions](https://github.com/ossy/ossy/discussions)
- 📧 Email: support@ossy.io

## Useful Commands

```bash
# View logs
docker-compose logs -f ossy

# Restart application
docker-compose restart ossy

# Stop application
docker-compose down

# Update to latest version
git pull
docker-compose pull
docker-compose up -d

# Backup database
docker-compose exec postgres pg_dump -U ossy ossy > backup.sql

# Restore database
docker-compose exec -T postgres psql -U ossy ossy < backup.sql
```

## Success Checklist

- [ ] Application starts without errors
- [ ] Can login to web UI
- [ ] Can see default repositories
- [ ] Maven can download artifacts
- [ ] NPM can download packages
- [ ] Can upload artifacts to hosted repositories
- [ ] Health check returns UP
- [ ] Metrics endpoint accessible

## Support

If you encounter any issues:

1. Check the [Troubleshooting](#troubleshooting) section
2. Review logs for error messages
3. Search [existing issues](https://github.com/ossy/ossy/issues)
4. Create a new issue with:
   - Ossy version
   - Java version
   - Operating system
   - Error messages
   - Steps to reproduce

---

**Congratulations! 🎉**

You now have Ossy running. Start caching your dependencies and enjoy faster builds!
