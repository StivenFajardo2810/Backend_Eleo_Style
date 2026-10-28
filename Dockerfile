# ------------------------------------------------------------
# Dockerfile to build and run the Spring Boot backend (Java 25)
# ------------------------------------------------------------

# ---------- Build stage ----------
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Copy Maven wrapper and pom files (adjust if you use Gradle)
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Resolve dependencies (cached between builds)
RUN ./mvnw dependency:go-offline -B

# Copy the source code
COPY src ./src

# Package the application (skip tests for speed; run them locally first)
RUN ./mvnw clean package -DskipTests -B

# ---------- Runtime stage ----------
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Pull the built JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the default Spring‑Boot port (you can change via SERVER_PORT env)
EXPOSE 8080

# Optional: set Spring profile (override with -e flag when running the container)
ENV SPRING_PROFILES_ACTIVE=prod

# Entrypoint – run the fat JAR
ENTRYPOINT ["java","-jar","/app/app.jar"]
