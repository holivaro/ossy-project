# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2024-01-XX

### Added
- Maven proxy repository support
- Maven hosted repository support
- NPM proxy registry support
- NPM hosted registry support
- JWT-based authentication
- Role-based access control
- Filesystem storage backend
- S3 storage backend
- REST API for repository management
- Web UI for browsing repositories
- Docker support with Docker Compose
- Prometheus metrics endpoint
- Health check endpoints
- H2 database for development
- PostgreSQL support for production
- Automatic artifact caching
- Checksum validation (SHA1, MD5)
- Default admin user creation
- Default repository initialization

### Security
- BCrypt password hashing
- JWT token authentication
- Secure password storage
- HTTPS support

## [0.1.0] - Initial Development

### Added
- Project structure
- Core domain models
- Basic repository operations

[Unreleased]: https://github.com/ossy/ossy/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/ossy/ossy/releases/tag/v1.0.0
[0.1.0]: https://github.com/ossy/ossy/releases/tag/v0.1.0
