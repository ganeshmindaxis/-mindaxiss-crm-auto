# Multi-stage Dockerfile for MindAxiss AI Suite / Spring Boot Backend + WhatsApp Gateway
# Stage 1: Build Spring Boot Backend JAR
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw
COPY src src
RUN ./mvnw clean package -DskipTests

# Stage 2: Install Node.js dependencies for WhatsApp Gateway
FROM node:20-slim AS node-build
WORKDIR /app/whatsapp-gateway
COPY whatsapp-gateway/package*.json ./
RUN npm install --omit=dev

# Stage 3: Production Runner with Java 21 + Node.js 20
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Install Node.js runtime for WhatsApp Gateway
RUN apt-get update && apt-get install -y curl ca-certificates && \
    curl -fsSL https://deb.nodesource.com/setup_20.x | bash - && \
    apt-get install -y nodejs && \
    rm -rf /var/lib/apt/lists/*

# Copy backend JAR
COPY --from=build /app/target/*.jar app.jar

# Copy WhatsApp Gateway source and node_modules
COPY whatsapp-gateway /app/whatsapp-gateway
COPY --from=node-build /app/whatsapp-gateway/node_modules /app/whatsapp-gateway/node_modules

# Copy startup orchestrator script
COPY start.sh /app/start.sh
RUN sed -i 's/\r$//' /app/start.sh && chmod +x /app/start.sh

EXPOSE 8080
ENTRYPOINT ["/app/start.sh"]
