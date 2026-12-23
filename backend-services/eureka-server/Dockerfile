# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/*.war /app/app.war
RUN chown spring:spring /app/app.war
USER spring

ENV SERVER_PORT=8761
ENV SPRING_APPLICATION_NAME=eureka-server
ENV EUREKA_CLIENT_REGISTER_WITH_EUREKA=false
ENV EUREKA_CLIENT_FETCH_REGISTRY=false
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "/app/app.war"]
