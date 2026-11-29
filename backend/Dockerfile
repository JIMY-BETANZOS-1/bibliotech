# ETAPA 1: COMPILACION CON JAVA 21
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

COPY src/ src/
RUN ./mvnw -B -DskipTests package

# ETAPA 2: EJECUCION (solo el JRE y el jar, con un usuario sin privilegios)
FROM eclipse-temurin:25-jre

WORKDIR /app

RUN useradd --system --uid 1001 --no-create-home appuser
COPY --from=build /app/target/*.jar app.jar
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
