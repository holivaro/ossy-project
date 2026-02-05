# Deployment Guide

## Prerequisites

- Java 21+
- PostgreSQL 14+ (for production)
- Docker & Docker Compose (optional)
- 2GB RAM minimum, 4GB recommended

## Deployment Options

### 1. Docker Compose (Recommended)

The easiest way to deploy Ossy:

```bash
# Clone repository
git clone https://github.com/ossy/ossy.git
cd ossy

# Start services
docker-compose up -d

# Check logs
docker-compose logs -f ossy
```

Access at http://localhost:8080

### 2. Standalone JAR

Build and run as a standalone application:

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar
```

### 3. Kubernetes

Example Kubernetes deployment:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: ossy
spec:
  replicas: 2
  selector:
    matchLabels:
      app: ossy
  template:
    metadata:
      labels:
        app: ossy
    spec:
      containers:
      - name: ossy
        image: ossy:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: DATABASE_URL
          value: "jdbc:postgresql://postgres:5432/ossy"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: ossy-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
---
apiVersion: v1
kind: Service
metadata:
  name: ossy
spec:
  selector:
    app: ossy
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile (dev/prod) | - |
| `DATABASE_URL` | JDBC URL | jdbc:h2:file:./data/ossy |
| `DATABASE_USERNAME` | Database username | sa |
| `DATABASE_PASSWORD` | Database password | - |
| `JWT_SECRET` | JWT signing key | changeme |
| `STORAGE_TYPE` | Storage backend (filesystem/s3) | filesystem |
| `STORAGE_BASE_PATH` | Filesystem storage path | ./data/storage |
| `S3_BUCKET_NAME` | S3 bucket name | ossy-artifacts |
| `AWS_REGION` | AWS region | us-east-1 |
| `S3_ENDPOINT` | S3 endpoint (for MinIO) | - |

### Database Setup

#### PostgreSQL

```sql
CREATE DATABASE ossy;
CREATE USER ossy WITH PASSWORD 'your-password';
GRANT ALL PRIVILEGES ON DATABASE ossy TO ossy;
```

#### Schema Migration

Ossy uses Hibernate auto-DDL. For production, consider using Flyway or Liquibase:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
    locations: classpath:db/migration
```

### Storage Configuration

#### Filesystem Storage

```yaml
ossy:
  storage:
    type: filesystem
    filesystem:
      base-path: /var/lib/ossy
```

Ensure the directory exists and has proper permissions:

```bash
sudo mkdir -p /var/lib/ossy
sudo chown ossy:ossy /var/lib/ossy
```

#### S3 Storage

```yaml
ossy:
  storage:
    type: s3
    s3:
      bucket-name: ossy-artifacts
      region: us-east-1
```

For MinIO:

```yaml
ossy:
  storage:
    type: s3
    s3:
      bucket-name: ossy-artifacts
      region: us-east-1
      endpoint: http://minio:9000
```

Set AWS credentials:

```bash
export AWS_ACCESS_KEY_ID=your-access-key
export AWS_SECRET_ACCESS_KEY=your-secret-key
```

## Reverse Proxy Setup

### Nginx

```nginx
upstream ossy {
    server localhost:8080;
}

server {
    listen 80;
    server_name repo.example.com;

    client_max_body_size 500M;

    location / {
        proxy_pass http://ossy;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### Apache

```apache
<VirtualHost *:80>
    ServerName repo.example.com
    
    ProxyPreserveHost On
    ProxyPass / http://localhost:8080/
    ProxyPassReverse / http://localhost:8080/
    
    LimitRequestBody 524288000
</VirtualHost>
```

## SSL/TLS Configuration

Use Let's Encrypt with Certbot:

```bash
sudo certbot --nginx -d repo.example.com
```

Or configure in application:

```yaml
server:
  port: 8443
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: changeit
    key-store-type: PKCS12
```

## Monitoring

### Prometheus

Ossy exposes metrics at `/actuator/prometheus`:

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'ossy'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/actuator/prometheus'
```

### Grafana Dashboard

Import the Ossy dashboard (ID: TBD) or create custom dashboards using metrics:
- `ossy_repository_requests_total`
- `ossy_artifact_downloads_total`
- `ossy_storage_size_bytes`

## Backup and Recovery

### Database Backup

```bash
# PostgreSQL
pg_dump -U ossy ossy > ossy_backup.sql

# Restore
psql -U ossy ossy < ossy_backup.sql
```

### Storage Backup

```bash
# Filesystem
tar -czf ossy_storage_backup.tar.gz /var/lib/ossy

# S3
aws s3 sync s3://ossy-artifacts s3://ossy-artifacts-backup
```

## Performance Tuning

### JVM Options

```bash
java -XX:+UseZGC \
     -XX:+ZGenerational \
     -Xms1g \
     -Xmx4g \
     -XX:MaxMetaspaceSize=512m \
     -jar ossy-app.jar
```

### Database Connection Pool

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

### Cache Configuration

Enable Redis for distributed caching:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
  cache:
    type: redis
```

## Troubleshooting

### Check Application Health

```bash
curl http://localhost:8080/actuator/health
```

### View Logs

```bash
# Docker
docker-compose logs -f ossy

# Systemd
journalctl -u ossy -f
```

### Common Issues

**Out of Memory**
- Increase JVM heap size
- Check for memory leaks in logs

**Slow Performance**
- Enable caching
- Increase database connection pool
- Use S3 storage for better I/O

**Authentication Failures**
- Verify JWT secret is set
- Check user credentials in database
- Review security logs

## High Availability Setup

### Load Balancer Configuration

Use HAProxy or AWS ALB:

```
frontend ossy_frontend
    bind *:80
    default_backend ossy_backend

backend ossy_backend
    balance roundrobin
    server ossy1 10.0.1.10:8080 check
    server ossy2 10.0.1.11:8080 check
```

### Shared Storage

All instances must use shared storage:
- S3 for cloud deployments
- NFS for on-premise deployments

### Database Replication

Use PostgreSQL streaming replication for read replicas.

## Security Hardening

1. Change default admin password
2. Use strong JWT secret (256+ bits)
3. Enable HTTPS
4. Restrict network access
5. Regular security updates
6. Enable audit logging
7. Use secrets management (Vault, AWS Secrets Manager)

## Maintenance

### Cleanup Old Artifacts

```sql
DELETE FROM artifacts 
WHERE last_accessed_at < NOW() - INTERVAL '90 days';
```

### Database Vacuum

```sql
VACUUM ANALYZE;
```

### Update Application

```bash
# Docker
docker-compose pull
docker-compose up -d

# Standalone
./update.sh
```
