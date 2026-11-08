# Stage 1: Build the application
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /workspace

# Copy Maven project descriptors
COPY pom.xml ./
COPY payment-service/pom.xml payment-service/pom.xml
COPY account-service/pom.xml account-service/pom.xml

# Copy application source code
COPY payment-service/src payment-service/src

# Build the payment-service module
RUN mvn -B -ntp -pl payment-service -am \
    -Dmaven.test.skip=true package

# Stage 2: Run the application
FROM eclipse-temurin:25-jre-noble

WORKDIR /app

# Create a non-root user
RUN groupadd --system payflux \
    && useradd --system --gid payflux payflux

# Copy executable Spring Boot JAR
COPY --from=build /workspace/payment-service/target/payment-service-1.0.0.jar app.jar

RUN chown payflux:payflux app.jar

USER payflux

ENTRYPOINT ["java", "-jar", "/app/app.jar"]