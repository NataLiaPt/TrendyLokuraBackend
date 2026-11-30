# ---------------------------------------------------------------------
# Imagen del backend Spring Boot (Java 21)
# Compilacion en dos etapas: Maven con JDK y ejecucion en JRE.
# ---------------------------------------------------------------------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q -DskipTests package

# ---------------------------------------------------------------------
FROM eclipse-temurin:21-jre
WORKDIR /app

# curl solo para el healthcheck de compose.yaml
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

RUN useradd --system --create-home --uid 1001 trendy
USER trendy

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
