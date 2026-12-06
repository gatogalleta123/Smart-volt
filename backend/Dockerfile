# 1. Etapa de compilación usando Java 21
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copia los archivos del proyecto y compila el JAR sin ejecutar tests
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# 2. Etapa de ejecución liviana
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copia el archivo .jar generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Expone el puerto por defecto de Spring Boot
EXPOSE 8080

# Comando para iniciar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]