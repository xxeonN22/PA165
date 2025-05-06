FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY . .

RUN mvn -B -pl game-service -am clean package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/game-service/target/game-service-*.jar app.jar
CMD ["java", "-jar", "app.jar"]