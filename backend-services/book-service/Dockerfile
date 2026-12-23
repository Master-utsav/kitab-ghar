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

ENV SERVER_PORT=8083
ENV SPRING_APPLICATION_NAME=book-service
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.war"]
