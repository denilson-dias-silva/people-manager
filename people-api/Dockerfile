# Estágio de Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
# Força o empacotamento executável completo do Spring Boot
RUN mvn clean compile spring-boot:repackage -DskipTests

# Estágio de Execução
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/people-api-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]