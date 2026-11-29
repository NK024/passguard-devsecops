# ============================================================
# Stage 1 - BUILD: a full Maven + JDK image compiles the app
# ============================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml first and download dependencies:
# Docker caches this layer, so rebuilds are much faster when only the code changes.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Tests are skipped here because the CI pipeline already ran them.
RUN mvn -B -q package -DskipTests

# ============================================================
# Stage 2 - RUN: a small image with only the Java runtime (JRE)
# No Maven, no source code, no compiler -> smaller and fewer vulnerabilities
# ============================================================
FROM eclipse-temurin:21-jre-alpine

# Security: never run the app as root inside the container
RUN addgroup -S passguard && adduser -S passguard -G passguard
WORKDIR /app
COPY --from=build /app/target/passguard.jar app.jar
USER passguard

EXPOSE 8080

# Docker checks every 30s that the app is still healthy
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
