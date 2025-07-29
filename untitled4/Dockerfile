FROM --platform=$BUILDPLATFORM maven:3.8.5-eclipse-temurin-17 AS build
COPY . .
RUN mvn dependency:go-offline
RUN mvn --batch-mode clean compile assembly:single

# Expose the application port
EXPOSE 8080

# Run the application
CMD ["java","-jar","target/Main.jar"]