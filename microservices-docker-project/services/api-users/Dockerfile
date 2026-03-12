# =============================================================================
# Multi-stage build para api-users (Java 21 + Spring Boot)
# =============================================================================

# ── Stage 1: Build ─────────────────────────────────────────────────────────
FROM maven:3.9.8-eclipse-temurin-21-alpine AS builder

LABEL stage="builder"
WORKDIR /build

# Cache de dependências Maven (camada separada)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Compila a aplicação
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: Runtime ───────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL maintainer="Microservices Project"
LABEL service="api-users"
LABEL version="1.0.0"

WORKDIR /app

# Usuário não-root para segurança
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copia apenas o JAR final
COPY --from=builder /build/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser

# Variáveis de ambiente padrão (sobrescritas pelo docker-compose)
ENV DB_HOST=database \
    DB_PORT=5432 \
    DB_NAME=microservices_db \
    DB_USER=postgres \
    DB_PASSWORD=postgres123 \
    PORT=5001 \
    JAVA_OPTS="-Xms128m -Xmx256m -XX:+UseContainerSupport"

EXPOSE 5001

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget -q --spider http://localhost:5001/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
