# ---------- Stage 1: build + test ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache de dependencias primero
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline

# Copiamos el código
COPY src ./src

# Ejecuta TODO: unit tests + integration tests (Failsafe) + Karate (si está como IT)
# Si todavía no tienes Failsafe configurado, cámbialo por "mvn -q -e test"
RUN mvn -q -e clean verify

# ---------- Stage 2: runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copiamos el jar generado
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
