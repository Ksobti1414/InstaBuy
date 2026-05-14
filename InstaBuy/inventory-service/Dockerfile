FROM maven:3.8.1-openjdk-17 AS build

WORKDIR /build

COPY pom.xml .
COPY common-service common-service/
COPY inventory-service inventory-service/

RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim

WORKDIR /app

COPY --from=build /build/inventory-service/target/inventory-service-1.0.0.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
