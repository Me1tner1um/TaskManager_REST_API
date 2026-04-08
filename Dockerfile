# Этап 1 — сборка
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Сначала скачиваем зависимости отдельно — Docker закеширует этот слой
# и при следующей сборке не будет скачивать заново если pom.xml не менялся
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

# Этап 2 — финальный образ
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]