# ---------- Etapa 1: compilación (Maven + JDK 21) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Primero solo el pom.xml: Docker reutiliza esta capa si no cambian las dependencias
COPY pom.xml ./
RUN mvn -B dependency:go-offline
COPY src/ src/
# Las pruebas corren en el pipeline de GitHub Actions, no al construir la imagen
RUN mvn -B -DskipTests package

# ---------- Etapa 2: ejecución (solo JRE 21 + el JAR) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
