# ================================================================
# Stage 1: Build con Maven + JDK 21
# ================================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar descriptor de dependencias primero para aprovechar caché de capas
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar código fuente y compilar
COPY src ./src
RUN mvn package -DskipTests -B

# ================================================================
# Stage 2: Imagen de ejecución liviana
# ================================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiar el JAR generado
COPY --from=build /app/target/*.jar app.jar

# Copiar el wallet de Oracle (requerido en runtime)
# La URL en application.properties usa: ${user.dir}/opt/oracle/wallet
COPY opt ./opt

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
