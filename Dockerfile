# ─── Stage 1 : Build Maven ───────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY code_src/backend ./code_src/backend
COPY code_src/test    ./code_src/test

RUN mvn clean package -DskipTests -B

# ─── Stage 2 : Image finale légère ───────────────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar
COPY code_src/frontend /app/static

RUN mkdir -p /app/data/uploads

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
