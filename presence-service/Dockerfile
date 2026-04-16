FROM maven:3.9.6-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml ./pom.xml
COPY common/pom.xml ./common/pom.xml
COPY common/src ./common/src
COPY presence-service/pom.xml ./presence-service/pom.xml
COPY presence-service/src ./presence-service/src
RUN mvn -pl common install -q -DskipTests
RUN mvn -pl presence-service package -q -DskipTests -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/presence-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
