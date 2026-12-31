# ─────────────────────────────────────────
# STAGE 1 — Build the app using Maven
# ─────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Set working directory inside container
WORKDIR /app

# Copy pom.xml first (layer caching — faster rebuilds)
COPY pom.xml .

# Download all dependencies (cached if pom.xml unchanged)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the JAR, skip tests (tests already run separately)
RUN mvn clean package -DskipTests

# ─────────────────────────────────────────
# STAGE 2 — Run the app on a slim JRE image
# ─────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

# Set working directory
WORKDIR /app

# Copy only the built JAR from Stage 1
COPY --from=builder /app/target/*.jar app.jar
RUN addgroup -S app && adduser -S app -G app
USER app

EXPOSE 8085

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s \
  CMD wget -qO- http://localhost:8085/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]