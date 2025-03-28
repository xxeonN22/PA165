FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY . /app

RUN mvn clean package -pl user-service -am -DskipTests

FROM eclipse-temurin:21.0.2_13-jre-jammy
WORKDIR /app
COPY --from=build /app/user-service/target/user-service-*.jar app.jar
CMD ["java","-jar","app.jar"]