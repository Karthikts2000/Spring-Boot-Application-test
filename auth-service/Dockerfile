# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the application
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the fat jar from the build stage
COPY --from=build /app/target/auth-service.jar app.jar

# Service configuration (override at runtime)
ENV SERVER_PORT=8081 \
    SPRING_PROFILES_ACTIVE=docker \
    DB_URL="jdbc:mysql://mysql:3306/auth_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
    DB_USER=root \
    DB_PASSWORD=root \
    EUREKA_URI=http://eureka-server:8761/eureka \
    ZIPKIN_URI=http://zipkin:9411/api/v2/spans \
    JWT_SECRET=ZW1zLWF1dGgtc2VydmljZS1zdXBlci1zZWNyZXQta2V5LWZvci1qd3Qtc2lnbmluZy1jaGFuZ2UtaW4tcHJvZHVjdGlvbg \
    JWT_EXPIRATION=3600000

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
