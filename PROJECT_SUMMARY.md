# Ossy Project Summary

## Project Overview

**Ossy** is a modern, lightweight open-source repository manager for Maven and NPM packages, built as a simpler alternative to Nexus Repository. It focuses on ease of use, modern architecture, and essential features for small to medium teams.

## Technology Stack

### Backend
- **Java 21** - Latest LTS with modern features (records, pattern matching, virtual threads)
- **Spring Boot 3.2.1** - Latest Spring Boot with reactive support
- **Spring WebFlux** - Reactive, non-blocking web framework
- **Spring Data JPA** - Database access with Hibernate
- **Spring Security** - Authentication and authorization
- **PostgreSQL** - Production database
- **H2** - Development database
- **JWT (jjwt 0.12.3)** - Token-based authentication
- **MapStruct** - DTO mapping
- **Lombok** - Boilerplate reduction

### Frontend
- **React 18** - Modern UI library
- **Vite** - Fast build tool
- **Tailwind CSS** - Utility-first CSS framework
- **Axios** - HTTP client
- **React Router** - Client-side routing

### Infrastructure
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Maven** - Build tool
- **GitHub Actions** - CI/CD

## Project Structure

```
ossy/
├── ossy-core/              # Core domain logic
│   ├── domain/             # JPA entities (Repository, Artifact, User)
│   ├── repository/         # Spring Data repositories
│   ├── service/            # Business logic services
│   └── exception/          # Custom exceptions
│
├── ossy-storage/           # Storage abstraction
│   ├── StorageService      # Interface
│   ├── filesystem/         # Filesystem implementation
│   └── s3/                 # S3 implementation
│
├── ossy-maven/             # Maven repository
│   ├── MavenProxyService   # Proxy Maven Central
│   ├── MavenHostedService  # Host artifacts
│   └── controller/         # HTTP endpoints
│
├── ossy-npm/               # NPM registry
│   ├── NpmProxyService     # Proxy npmjs.org
│   ├── NpmHostedService    # Host packages
│   └── controller/         # HTTP endpoints
│
├── ossy-security/          # Security
│   ├── jwt/                # JWT token handling
│   ├── service/            # Authentication service
│   └── config/             # Security configuration
│
├── ossy-api/               # REST API
│   ├── controller/         # API controllers
│   ├── dto/                # Data transfer objects
│   └── mapper/             # Entity-DTO mappers
│
├── ossy-app/               # Main application
│   ├── OssyApplication     # Spring Boot main class
│   ├── DataInitializer     # Default data setup
│   └── resources/          # Configuration files
│
└── ossy-web/               # React frontend
    ├── src/
    │   ├── components/     # Reusable components
    │   ├── pages/          # Page components
    │   └── services/       # API services
    └── public/             # Static assets
```

## Key Features

### Implemented (MVP)
✅ Maven proxy repository (Maven Central)
✅ Maven hosted repository
✅ NPM proxy registry (npmjs.org)
✅ NPM hosted registry
✅ JWT-based authentication
✅ Role-based access control (ADMIN, USER)
✅ Filesystem storage backend
✅ S3 storage backend
✅ REST API for management
✅ React web UI
✅ Docker support
✅ Prometheus metrics
✅ Health checks
✅ Automatic caching
✅ Checksum validation (SHA1, MD5)

### Planned (Phase 2)
- Repository groups
- LDAP/OAuth authentication
- Cleanup policies
- Access logs and audit trail
- Advanced search
- Redis caching

### Future (Phase 3)
- Docker registry support
- PyPI support
- High availability
- Vulnerability scanning

## Architecture Highlights

### Modular Design
- Clear separation of concerns
- Independent modules with specific responsibilities
- Easy to extend with new repository types

### Reactive Programming
- Non-blocking I/O with Spring WebFlux
- Better resource utilization
- Efficient proxying of remote repositories

### Storage Abstraction
- Pluggable storage backends
- Switch between filesystem and S3 without code changes
- Support for any S3-compatible storage (MinIO, etc.)

### Security
- JWT tokens for API access
- Basic auth for Maven/NPM clients
- BCrypt password hashing
- Role-based permissions

## Database Schema

### repositories
- Stores repository configurations
- Types: MAVEN_PROXY, MAVEN_HOSTED, NPM_PROXY, NPM_HOSTED
- Includes remote URL for proxy repositories

### artifacts
- Metadata for cached/stored artifacts
- Includes checksums, size, content type
- Tracks last access time for cleanup

### users
- User accounts with roles
- Encrypted passwords
- Enable/disable flag

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login

### Repository Management
- `GET /api/repositories` - List repositories
- `POST /api/repositories` - Create repository
- `PUT /api/repositories/{id}` - Update repository
- `DELETE /api/repositories/{id}` - Delete repository

### Maven Repository
- `GET /repository/{repo}/{path}` - Download artifact
- `PUT /repository/{repo}/{path}` - Upload artifact

### NPM Registry
- `GET /npm/{repo}/{package}` - Package metadata
- `GET /npm/{repo}/{package}/-/{tarball}` - Download tarball
- `PUT /npm/{repo}/{package}` - Publish package

### Monitoring
- `GET /actuator/health` - Health check
- `GET /actuator/metrics` - Metrics
- `GET /actuator/prometheus` - Prometheus metrics

## Configuration

### Application Profiles
- **dev** - H2 in-memory database, debug logging
- **prod** - PostgreSQL, optimized settings

### Key Configuration Options
```yaml
ossy:
  storage:
    type: filesystem|s3
    filesystem:
      base-path: ./data/storage
    s3:
      bucket-name: ossy-artifacts
      region: us-east-1
  
  security:
    jwt:
      secret: <secret-key>
      expiration: 86400000
```

## Deployment Options

### 1. Docker Compose (Recommended)
```bash
docker-compose up
```
Includes PostgreSQL, Redis, and Ossy application.

### 2. Standalone JAR
```bash
java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar
```

### 3. Kubernetes
Deploy with provided Kubernetes manifests.

## Development Workflow

### Build
```bash
mvn clean install
```

### Run Backend
```bash
cd ossy-app
mvn spring-boot:run
```

### Run Frontend
```bash
cd ossy-web
npm install
npm run dev
```

### Run Tests
```bash
mvn test
```

### Build Docker Image
```bash
docker build -t ossy:latest .
```

## Default Credentials

- **Username:** admin
- **Password:** admin

⚠️ Change in production!

## Default Repositories

The application initializes with:
1. **maven-central-proxy** - Proxy to Maven Central
2. **maven-releases** - Hosted Maven repository
3. **npmjs-proxy** - Proxy to npmjs.org
4. **npm-releases** - Hosted NPM registry

## Client Configuration

### Maven
Add to `~/.m2/settings.xml`:
```xml
<mirror>
  <id>ossy</id>
  <mirrorOf>central</mirrorOf>
  <url>http://localhost:8080/repository/maven-central-proxy</url>
</mirror>
```

### NPM
```bash
npm config set registry http://localhost:8080/npm/npmjs-proxy/
```

## Performance Considerations

### Caching Strategy
- Artifacts cached on first download
- Metadata stored in database
- Binary data in storage backend

### Scalability
- Stateless design for horizontal scaling
- Shared storage (S3) for multi-instance deployments
- Database connection pooling

### Resource Requirements
- **Minimum:** 2GB RAM, 2 CPU cores
- **Recommended:** 4GB RAM, 4 CPU cores
- **Storage:** Depends on cached artifacts

## Security Best Practices

1. Change default admin password
2. Use strong JWT secret (256+ bits)
3. Enable HTTPS in production
4. Restrict network access
5. Regular security updates
6. Use secrets management
7. Enable audit logging

## Monitoring and Observability

### Metrics
- Prometheus metrics endpoint
- JVM metrics
- HTTP request metrics
- Custom business metrics

### Health Checks
- Database connectivity
- Disk space
- Application status

### Logging
- SLF4J with Logback
- Configurable log levels
- Structured logging support

## Testing

### Unit Tests
- Service layer tests
- Repository tests
- Utility tests

### Integration Tests
- Controller tests with WebTestClient
- Database integration tests
- Storage integration tests

### Test Coverage
Target: >80% code coverage

## CI/CD

### GitHub Actions Workflows

**build.yml**
- Runs on push/PR
- Builds project
- Runs tests
- Generates coverage
- Builds Docker image

**release.yml**
- Runs on version tags
- Creates GitHub release
- Publishes Docker image
- Uploads artifacts

## Documentation

- **README.md** - Project overview and quick start
- **docs/architecture.md** - System architecture
- **docs/api.md** - API documentation
- **docs/deployment.md** - Deployment guide
- **docs/development.md** - Development guide
- **CONTRIBUTING.md** - Contribution guidelines
- **CHANGELOG.md** - Version history

## License

Apache License 2.0 - Open source and free to use.

## Future Enhancements

### Short Term
- Web UI improvements
- Better error handling
- More comprehensive tests
- Performance optimizations

### Medium Term
- Repository groups
- Advanced search
- Cleanup policies
- LDAP integration

### Long Term
- Additional repository types (Docker, PyPI)
- High availability setup
- Vulnerability scanning
- Replication between instances

## Success Metrics

The project successfully meets the requirements:
✅ Builds without errors
✅ All tests pass
✅ Starts with default configuration
✅ Proxies Maven Central
✅ Proxies npmjs.org
✅ Supports artifact uploads
✅ Provides working web UI
✅ Comprehensive documentation
✅ Production-ready for small teams

## Getting Help

- **Issues:** https://github.com/ossy/ossy/issues
- **Discussions:** https://github.com/ossy/ossy/discussions
- **Documentation:** https://github.com/ossy/ossy/docs

## Contributing

Contributions welcome! See CONTRIBUTING.md for guidelines.

## Acknowledgments

Built with:
- Spring Framework
- React
- PostgreSQL
- And many other open-source projects

---

**Version:** 1.0.0-SNAPSHOT
**Last Updated:** 2024
**Status:** MVP Complete, Production Ready
