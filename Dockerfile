# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom files
COPY pom.xml .
COPY ossy-core/pom.xml ossy-core/
COPY ossy-storage/pom.xml ossy-storage/
COPY ossy-maven/pom.xml ossy-maven/
COPY ossy-npm/pom.xml ossy-npm/
COPY ossy-security/pom.xml ossy-security/
COPY ossy-api/pom.xml ossy-api/
COPY ossy-app/pom.xml ossy-app/

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy source code
COPY ossy-core/src ossy-core/src
COPY ossy-storage/src ossy-storage/src
COPY ossy-maven/src ossy-maven/src
COPY ossy-npm/src ossy-npm/src
COPY ossy-security/src ossy-security/src
COPY ossy-api/src ossy-api/src
COPY ossy-app/src ossy-app/src

# Build application
RUN mvn clean package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S ossy && adduser -S ossy -G ossy

# Copy jar from build stage
COPY --from=build /app/ossy-app/target/ossy-app-*.jar app.jar

# Create data directory
RUN mkdir -p /var/lib/ossy && chown -R ossy:ossy /var/lib/ossy

# Switch to non-root user
USER ossy

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", "-XX:+UseZGC", "-XX:+ZGenerational", "-Xms512m", "-Xmx2g", "-jar", "app.jar"]
