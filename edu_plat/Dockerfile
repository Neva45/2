# 2/edu_plat/Dockerfile

# Этап 1: Сборка
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 1. Копируем и собираем локальную библиотеку
COPY price-calculator-lib /app/price-calculator-lib
RUN cd /app/price-calculator-lib && mvn clean install -DskipTests

# 2. Копируем и собираем саму платформу
COPY edu_plat /app/edu_plat
RUN cd /app/edu_plat && mvn clean package -DskipTests

# Этап 2: Запуск
FROM eclipse-temurin:21-jre
WORKDIR /app
# Копируем собранный jar-файл
COPY --from=build /app/edu_plat/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]