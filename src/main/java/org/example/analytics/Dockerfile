# Dockerfile for Analytics Service
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copy Gradle wrapper files first
COPY gradle ./gradle
COPY gradlew ./
RUN chmod +x gradlew

# Copy Gradle files
COPY build.gradle settings.gradle ./

# Copy source code
COPY src ./src

# Build the application using Gradle wrapper (skip tests for faster build)
RUN ./gradlew build -x test --no-daemon

# Runtime stage - use JDK to get jar command
FROM eclipse-temurin:25-jdk
WORKDIR /app

# Copy the built JAR
COPY --from=build /app/build/libs/ETS-0.0.1-SNAPSHOT.jar app.jar

# Expose Analytics Service port
EXPOSE 8081

# Extract JAR and run Analytics Service (using jar command which comes with JDK)
ENTRYPOINT ["sh", "-c", "jar -xf app.jar && java -cp '.:BOOT-INF/classes:BOOT-INF/lib/*' org.example.analytics.AnalyticsServiceApplication --spring.profiles.active=analytics"]

