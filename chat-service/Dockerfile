FROM maven:3.9.6-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml ./pom.xml
COPY common/pom.xml ./common/pom.xml
COPY common/src ./common/src
COPY chat-service/pom.xml ./chat-service/pom.xml
COPY chat-service/src ./chat-service/src
RUN mvn -pl common install -q -DskipTests
RUN mvn -pl chat-service package -q -DskipTests -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/chat-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
