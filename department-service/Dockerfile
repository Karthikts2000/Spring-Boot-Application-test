# ---- Stage 1: Build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Cache dependencies first (leveraging Docker layer caching)
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy sources and build the executable jar (skip tests for image build)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Stage 2: Runtime ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Create a non-root user for security
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

# Copy the built jar from the build stage
COPY --from=build /build/target/department-service.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
