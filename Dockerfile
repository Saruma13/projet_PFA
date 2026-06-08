# ===========================================================================
#  Dockerfile RACINE - pour Hugging Face Spaces (Docker, gratuit, sans carte)
#  HF Spaces construit le Dockerfile situe a la racine du depot.
#  Le code de l'application se trouve dans le sous-dossier backend/.
# ===========================================================================

# --- Etape 1 : construction du JAR avec Maven ---
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/pom.xml .
RUN mvn -B dependency:go-offline
COPY backend/src ./src
RUN mvn -B -DskipTests clean package

# --- Etape 2 : image d'execution legere ---
FROM eclipse-temurin:17-jre
WORKDIR /app

# Repertoire de donnees (base SQLite + fichiers televerses)
RUN mkdir -p /app/data/uploads

COPY --from=build /app/target/*.jar app.jar

# Valeurs par defaut (surchargeables par variables d'environnement)
ENV STORAGE_LOCATION=/app/data/uploads
ENV DB_URL=jdbc:sqlite:/app/data/livrables.db
# Hugging Face Spaces expose le port 7860 par defaut
ENV PORT=7860

EXPOSE 7860

ENTRYPOINT ["java", "-jar", "app.jar"]
