# Build stage
FROM maven:3.9.13-eclipse-temurin-21-noble AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DexcludedGroups=mongodb

# Runtime stage
FROM eclipse-temurin:21-jre-noble

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

USER 10001:10001

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]