# syntax=docker/dockerfile:1
FROM --platform=$BUILDPLATFORM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/ src/
RUN mvn -B -ntp package

FROM eclipse-temurin:21-jre-jammy AS runtime
LABEL org.opencontainers.image.source="https://github.com/ShabbaAme/size-cli"
WORKDIR /app
COPY --from=build /build/target/size-service.jar /app/size-service.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/size-service.jar"]
