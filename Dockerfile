# Use a JDK image
FROM eclipse-temurin:25-jdk-jammy

# Set working directory
WORKDIR /app

# Copy jar file
COPY build/libs/analytics-service.jar app.jar

# Expose port (match your Spring Boot port)
EXPOSE 8080

# Run the application
ENTRYPOINT ["java","-jar","app.jar"]

