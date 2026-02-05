# Ossy Architecture

## Overview

Ossy is built as a modular Spring Boot application using reactive programming with Spring WebFlux. The architecture follows clean architecture principles with clear separation of concerns.

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Clients                              │
│  (Maven CLI, NPM CLI, Web Browser, REST API Clients)        │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    Spring WebFlux Layer                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   Maven      │  │     NPM      │  │   REST API   │     │
│  │  Controller  │  │  Controller  │  │  Controller  │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     Service Layer                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │Maven Proxy/  │  │ NPM Proxy/   │  │ Repository   │     │
│  │Hosted Service│  │Hosted Service│  │   Service    │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
                            │
                ┌───────────┴───────────┐
                ▼                       ▼
┌──────────────────────────┐  ┌──────────────────────────┐
│   Storage Abstraction    │  │      Domain Layer        │
│  ┌────────┐  ┌────────┐ │  │  ┌────────────────────┐ │
│  │  File  │  │   S3   │ │  │  │  JPA Repositories  │ │
│  │ System │  │Storage │ │  │  │   & Entities       │ │
│  └────────┘  └────────┘ │  │  └────────────────────┘ │
└──────────────────────────┘  └──────────────────────────┘
        │                              │
        ▼                              ▼
┌──────────────┐            ┌──────────────────┐
│  Filesystem  │            │   PostgreSQL     │
│   or S3      │            │   or H2 DB       │
└──────────────┘            └──────────────────┘
```

## Module Structure

### ossy-core
Core domain models and business logic. Contains:
- **Domain Entities**: Repository, Artifact, User
- **JPA Repositories**: Data access interfaces
- **Services**: Core business logic
- **Exceptions**: Custom exception hierarchy

### ossy-storage
Storage abstraction layer providing pluggable storage backends:
- **StorageService Interface**: Common storage operations
- **FilesystemStorageService**: Local filesystem implementation
- **S3StorageService**: AWS S3/MinIO implementation

### ossy-maven
Maven repository implementation:
- **MavenProxyService**: Proxies Maven Central
- **MavenHostedService**: Handles artifact uploads
- **MavenRepositoryController**: HTTP endpoints for Maven clients

### ossy-npm
NPM registry implementation:
- **NpmProxyService**: Proxies npmjs.org
- **NpmHostedService**: Handles package publishing
- **NpmRepositoryController**: HTTP endpoints for NPM clients

### ossy-security
Security and authentication:
- **JWT Token Provider**: Token generation and validation
- **Spring Security Config**: Security rules and filters
- **Authentication Service**: User authentication logic

### ossy-api
REST API for management:
- **Controllers**: Repository and user management endpoints
- **DTOs**: Data transfer objects
- **Mappers**: Entity to DTO mapping with MapStruct

### ossy-app
Main application module:
- **OssyApplication**: Spring Boot main class
- **Configuration**: Application properties
- **Data Initializer**: Default data setup

## Key Design Decisions

### Reactive Programming
Uses Spring WebFlux for non-blocking I/O, enabling better resource utilization when proxying remote repositories.

### Storage Abstraction
Pluggable storage allows switching between filesystem and S3 without code changes, supporting different deployment scenarios.

### Modular Architecture
Clear module boundaries enable:
- Independent testing
- Easy feature additions
- Clear dependency management

### Security Model
- JWT-based authentication for API access
- Basic auth support for Maven/NPM clients
- Role-based access control (ADMIN, USER, DEPLOY)

## Data Flow

### Artifact Download (Proxy Repository)
1. Client requests artifact
2. Controller receives request
3. Service checks local cache
4. If not cached, proxy from remote repository
5. Store in local cache
6. Return to client

### Artifact Upload (Hosted Repository)
1. Client uploads artifact
2. Controller authenticates request
3. Service validates artifact
4. Store in storage backend
5. Save metadata to database
6. Return success response

## Database Schema

### repositories
- id (PK)
- name (unique)
- type (enum)
- remote_url
- enabled
- created_at
- updated_at

### artifacts
- id (PK)
- repository_id (FK)
- path
- group_id
- artifact_id
- version
- size
- content_type
- created_at
- last_accessed_at

### users
- id (PK)
- username (unique)
- email (unique)
- password (hashed)
- enabled
- created_at
- updated_at

## Scalability Considerations

### Horizontal Scaling
- Stateless design allows multiple instances
- Shared database and storage
- Load balancer distributes requests

### Caching
- Artifact metadata cached in database
- Binary artifacts cached in storage
- Optional Redis for distributed caching

### Storage
- Filesystem for single-node deployments
- S3 for distributed deployments
- Supports any S3-compatible storage (MinIO, etc.)

## Security

### Authentication
- JWT tokens for API access
- Basic auth for Maven/NPM clients
- BCrypt password hashing

### Authorization
- Role-based access control
- Repository-level permissions
- Admin operations restricted

### Data Protection
- HTTPS recommended for production
- Secure password storage
- Token expiration and refresh
