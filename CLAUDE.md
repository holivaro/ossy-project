# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Ossy is an open-source repository manager for Maven and NPM packages, built on Spring Boot 3.2.1 with Spring WebFlux (reactive). It supports proxy repositories (caching from Maven Central / npmjs.org) and hosted repositories (uploading custom artifacts).

## Build & Run Commands

```bash
# Build everything (all modules)
mvn clean install

# Run the application (dev mode with H2)
mvn spring-boot:run -pl ossy-app

# Run all unit tests
mvn test

# Run a single test class
mvn test -pl ossy-core -Dtest=RepositoryServiceTest

# Run integration tests
mvn verify

# Format code (Google Java Style, enforced by Spotless)
mvn spotless:apply

# Docker Compose (includes PostgreSQL + Redis)
docker-compose up
```

## Architecture

**Multi-module Maven project** with Java 21. Root package: `io.ossy`.

Module dependency graph:
```
ossy-app (Spring Boot main, aggregates all modules)
├── ossy-api        → REST controllers, DTOs, MapStruct mappers
│   ├── ossy-core
│   └── ossy-security
├── ossy-maven      → Maven proxy/hosted repository logic
│   ├── ossy-core
│   └── ossy-storage
├── ossy-npm        → NPM proxy/hosted registry logic
│   ├── ossy-core
│   └── ossy-storage
├── ossy-security   → JWT auth (jjwt), Spring Security config
│   └── ossy-core
├── ossy-storage    → StorageService interface + Filesystem/S3 implementations
│   └── ossy-core
└── ossy-core       → JPA entities (Repository, Artifact, User), Spring Data repos, services
```

**Key patterns:**
- **Reactive stack**: Spring WebFlux with Project Reactor (Mono/Flux). Controllers and proxy services are non-blocking.
- **Strategy pattern for storage**: `StorageService` interface with `FilesystemStorageService` and `S3StorageService` implementations, selected via config.
- **Proxy + caching**: Maven/NPM proxy services fetch from remote registries, cache locally via StorageService, and save artifact metadata to the database.
- **DTO mapping**: MapStruct mappers in ossy-api convert between JPA entities and API DTOs.
- **Constructor injection**: Lombok `@RequiredArgsConstructor` throughout.

## Key Technologies

- **Spring Boot 3.2.1** / Spring WebFlux / Spring Data JPA / Spring Security 6
- **Java 21**, Lombok 1.18.30, MapStruct 1.5.5.Final
- **JWT**: jjwt 0.12.3 (HMAC-SHA256)
- **Database**: H2 (dev, file-based at `./data/ossy`), PostgreSQL 14+ (prod)
- **Storage**: Filesystem (`./data/storage`) or AWS S3 (SDK 2.21.0)
- **Frontend**: React 18 + Vite 5 + Tailwind CSS (in `ossy-web/`)
- **API docs**: SpringDoc OpenAPI at `/swagger-ui.html`

## Profiles

- **default**: H2 file database, filesystem storage, `ddl-auto: update`
- **dev**: H2 in-memory, `ddl-auto: create-drop`, DEBUG logging
- **prod**: PostgreSQL (env vars for connection), `ddl-auto: validate`, S3 optional

## Conventions

- **Code style**: Google Java Style Guide, enforced via `mvn spotless:apply`
- **Commit messages**: Conventional commits — `type(scope): subject` (e.g., `feat(maven): add snapshot support`)
- **Branch naming**: `feature/`, `fix/`, `docs/`, `refactor/` prefixes
- **DataInitializer** in ossy-app seeds default admin user (`admin/admin`) and four default repositories on startup
