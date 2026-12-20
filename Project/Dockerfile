# ==============================================================================
# PropSphere - Global PropTech SaaS Dockerfile
# Multi-stage production build for maximum security and minimal image size
# Pinned to latest Eclipse Temurin 21.0.13 LTS patch release
# ==============================================================================

# Stage 1: Build application using Maven & Eclipse Temurin JDK 21
FROM eclipse-temurin:21.0.13_9-jdk-jammy AS builder
WORKDIR /build

# Copy Maven wrapper, POM, and dependency lockfile first to leverage Docker layer caching
COPY pom.xml mvnw lockfile.json ./
COPY .mvn .mvn/

# Ensure executable permissions on maven wrapper
RUN chmod +x ./mvnw

# Pre-fetch project dependencies and validate lockfile early (fail-fast)
RUN ./mvnw dependency:go-offline -B && \
    ./mvnw io.github.chains-project:maven-lockfile:validate -B

# Copy application source code
COPY src ./src

# Package production executable JAR and validate lockfile
RUN ./mvnw clean package -DskipTests -B

# ------------------------------------------------------------------------------
# Stage 2: Hardened Minimal Production JRE Runtime
# ------------------------------------------------------------------------------
FROM eclipse-temurin:21.0.13_9-jre-jammy AS runtime
WORKDIR /app

# Install curl for container HEALTHCHECK verification
RUN apt-get update && \
    apt-get install -y --no-install-recommends curl && \
    rm -rf /var/lib/apt/lists/*

# Create unprivileged application user for container security
RUN groupadd -r propsphere && useradd -r -g propsphere propsphere

# Create uploads directory and assign ownership
RUN mkdir -p /app/uploads && chown -R propsphere:propsphere /app

# Copy deterministic executable JAR artifact from builder stage
COPY --from=builder /build/target/propsphere-app.jar /app/propsphere-app.jar

# Switch to non-root user
USER propsphere:propsphere

# Expose Spring Boot HTTP port
EXPOSE 8081

# Healthcheck against the root endpoint using configured SERVER_PORT
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD curl -f http://localhost:${SERVER_PORT:-8081}/ || exit 1

# Configurable JVM & runtime environment defaults
ENV SERVER_PORT=8081 \
    SPRING_PROFILES_ACTIVE=prod \
    APP_UPLOAD_DIR=/app/uploads/ \
    DISABLE_AUTO_LAUNCH=true \
    JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0"

# Shell-form ENTRYPOINT expands JAVA_OPTS dynamically without rebuilding the image
ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS} -jar /app/propsphere-app.jar"]
