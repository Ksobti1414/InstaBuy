FROM maven:3.8.1-openjdk-17 AS build

WORKDIR /build

COPY pom.xml .
COPY common-service common-service/
COPY payment-service payment-service/

RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim

WORKDIR /app

COPY --from=build /build/payment-service/target/payment-service-1.0.0.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
