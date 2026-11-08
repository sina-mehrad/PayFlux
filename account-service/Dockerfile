
# Stage 1: Build the application
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /workspace

# Copy Maven project descriptors
COPY pom.xml ./
COPY payment-service/pom.xml payment-service/pom.xml
COPY account-service/pom.xml account-service/pom.xml

# Copy account-service source code
COPY account-service/src account-service/src

# Build account-service
RUN mvn -B -ntp -pl account-service -am \
    -Dmaven.test.skip=true package

# Stage 2: Run the application
FROM eclipse-temurin:25-jre-noble

WORKDIR /app

# Create a non-root user
RUN groupadd --system payflux \
    && useradd --system --gid payflux payflux

# Copy executable Spring Boot JAR
COPY --from=build /workspace/account-service/target/account-service-1.0.0.jar app.jar

RUN chown payflux:payflux app.jar

USER payflux

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]