# syntax=docker/dockerfile:1.7

FROM eclipse-temurin:21-jdk-alpine-3.24 AS builder

WORKDIR /workspace

COPY gradle gradle
COPY gradlew build.gradle.kts settings.gradle.kts ./
RUN chmod +x gradlew

RUN ./gradlew dependencies --no-daemon

COPY src src

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine-3.24 AS runtime

RUN addgroup -S bugborder && adduser -S bugborder -G bugborder

WORKDIR /app

COPY --from=builder --chown=bugborder:bugborder /workspace/build/libs/app.jar app.jar

USER bugborder

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -q -O - http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
