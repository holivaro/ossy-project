# Ossy Repository Manager

[![Build Status](https://github.com/ossy/ossy/workflows/build/badge.svg)](https://github.com/ossy/ossy/actions)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

Ossy is a modern, lightweight open-source repository manager for Maven and NPM packages. It provides a simpler alternative to Nexus Repository with a focus on ease of use and modern architecture.

## Features

- 🚀 **Maven Repository Support**: Proxy and hosted repositories for Maven artifacts
- 📦 **NPM Registry Support**: Proxy and hosted repositories for NPM packages
- 🔒 **Security**: JWT-based authentication with role-based access control
- 💾 **Flexible Storage**: Filesystem or S3-compatible storage backends
- 🎨 **Modern UI**: Clean React-based web interface
- 🐳 **Docker Ready**: Easy deployment with Docker and Docker Compose
- ⚡ **Reactive**: Built on Spring WebFlux for high performance
- 📊 **Monitoring**: Prometheus metrics and health checks

## Quick Start

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose (optional)

### Running with Docker Compose

```bash
docker-compose up
```

Access the application at http://localhost:8080

Default credentials:
- Username: `admin`
- Password: `admin`

### Building from Source

```bash
# Clone the repository
git clone https://github.com/ossy/ossy.git
cd ossy

# Build the project
mvn clean install

# Run the application
java -jar ossy-app/target/ossy-app-1.0.0-SNAPSHOT.jar
```

## Configuration

### Using Maven Repository

Add to your `settings.xml`:

```xml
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
```

### Using NPM Registry

```bash
# Set registry
npm config set registry http://localhost:8080/repository/npmjs-proxy/

# Login
npm login --registry=http://localhost:8080/repository/npmjs-proxy/
```

## Configuration Options

Create `application-prod.yml` or use environment variables:

```yaml
ossy:
  storage:
    type: filesystem  # or s3
    base-path: /var/lib/ossy
  security:
    jwt:
      secret: ${JWT_SECRET:changeme}
      expiration: 86400

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ossy
    username: ossy
    password: ${DB_PASSWORD}
```

### Environment Variables

- `JWT_SECRET`: Secret key for JWT token generation
- `DB_PASSWORD`: Database password
- `STORAGE_TYPE`: Storage backend (filesystem or s3)
- `STORAGE_BASE_PATH`: Base path for filesystem storage
- `AWS_ACCESS_KEY_ID`: AWS access key for S3 storage
- `AWS_SECRET_ACCESS_KEY`: AWS secret key for S3 storage

## API Documentation

Once running, access the API documentation at:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI Spec: http://localhost:8080/v3/api-docs

## Architecture

Ossy is built as a modular Spring Boot application:

- **ossy-core**: Domain models and core business logic
- **ossy-storage**: Pluggable storage abstraction (Filesystem, S3)
- **ossy-maven**: Maven repository implementation
- **ossy-npm**: NPM registry implementation
- **ossy-security**: Authentication and authorization
- **ossy-api**: REST API controllers
- **ossy-app**: Main application module

See [docs/architecture.md](docs/architecture.md) for detailed architecture documentation.

## Development

### Running Tests

```bash
mvn test
```

### Running Integration Tests

```bash
mvn verify
```

### Code Style

This project follows the Google Java Style Guide. Format your code before committing:

```bash
mvn spotless:apply
```

## Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Roadmap

### Phase 1 (MVP) ✅
- Maven proxy and hosted repositories
- NPM proxy and hosted repositories
- Basic authentication
- Web UI
- Filesystem storage

### Phase 2 (In Progress)
- Repository groups
- S3 storage backend
- LDAP/OAuth authentication
- Cleanup policies
- Prometheus metrics

### Phase 3 (Planned)
- Docker registry support
- PyPI support
- High availability
- Vulnerability scanning

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## Support

- 📖 [Documentation](docs/)
- 🐛 [Issue Tracker](https://github.com/ossy/ossy/issues)
- 💬 [Discussions](https://github.com/ossy/ossy/discussions)

## Acknowledgments

Built with:
- [Spring Boot](https://spring.io/projects/spring-boot)
- [React](https://reactjs.org/)
- [PostgreSQL](https://www.postgresql.org/)
