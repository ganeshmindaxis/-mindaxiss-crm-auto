# BizAuto360 — Production Deployment & DevOps Guide

This guide outlines containerized deployment using Docker and Docker Compose, as well as cloud deployment strategies for production environments.

---

## 1. Multi-Stage Dockerfile Overview

The repository root includes an enterprise multi-stage `Dockerfile`:

```dockerfile
# Stage 1: Build JAR using Eclipse Temurin 21
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
# Compile & Package
RUN ./mvnw clean package -DskipTests

# Stage 2: Minimal Production JRE Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S bizauto && adduser -S bizauto -G bizauto
COPY --from=builder /build/target/*.jar app.jar
USER bizauto
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 2. Docker Compose Stack

Run the entire platform (Spring Boot backend, MySQL 8 database, Redis 7 cache) in a single command:

```bash
docker-compose up -d --build
```

### Services Initialized:
- **`backend`**: Spring Boot 4.2.0 exposed on port `8080`.
- **`mysql`**: MySQL 8.0 with database `bizauto` exposed on port `3306`.
- **`redis`**: Redis 7.0 cache on port `6379`.

---

## 3. Production Hardening Checklist

1. **Database Passwords**: Replace default `root` and `admin` passwords with strong randomly generated secrets.
2. **JWT Secret**: Set a cryptographically secure 256-bit base64-encoded secret for `JWT_SECRET`.
3. **SSL / TLS**: Enforce HTTPS via an SSL termination proxy (Nginx, Caddy, AWS ALB, or Cloudflare).
4. **CORS Policy**: Restrict `SecurityConfig` CORS origins to your verified production domain(s).
5. **Database Backups**: Schedule automated daily MySQL backups using mysqldump or AWS RDS automated snapshots.
