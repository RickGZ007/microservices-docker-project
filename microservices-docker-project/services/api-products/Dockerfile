FROM maven:3.9.8-eclipse-temurin-21-alpine AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:21-jre-alpine AS runtime
LABEL maintainer="Microservices Project"
LABEL service="api-products"
LABEL version="1.0.0"
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /build/target/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser

ENV DB_HOST=database \
    DB_PORT=5432 \
    DB_NAME=microservices_db \
    DB_USER=postgres \
    DB_PASSWORD=postgres123 \
    PORT=5002 \
    JAVA_OPTS="-Xms128m -Xmx256m -XX:+UseContainerSupport"

EXPOSE 5002

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget -q --spider http://localhost:5002/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
