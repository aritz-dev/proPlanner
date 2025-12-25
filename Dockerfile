# Dockerfile para proPlanner
# Multi-stage build para optimizar el tamano de la imagen

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:17-jre
WORKDIR /app

# Crear usuario no-root por seguridad
RUN groupadd -r proplanner && useradd -r -g proplanner proplanner

# Copiar el WAR generado
COPY --from=build /app/target/*.war app.war

# Cambiar propietario
RUN chown -R proplanner:proplanner /app

# Usar usuario no-root
USER proplanner

# Puerto de la aplicacion
EXPOSE 8080

# Variables de entorno por defecto
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Comando de inicio
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.war"]
