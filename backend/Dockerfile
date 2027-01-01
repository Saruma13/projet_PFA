# ===========================================================================
#  Dockerfile multi-etapes - Plateforme de depot de livrables (ENSIAS)
#  Etape 1 : build du JAR avec Maven
#  Etape 2 : image d'execution legere (JRE seul)
# ===========================================================================

# --- Etape 1 : construction ---
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache des dependances : on copie d'abord le pom puis on telecharge
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Puis le code source et le packaging
COPY src ./src
RUN mvn -B -DskipTests clean package

# --- Etape 2 : execution ---
FROM eclipse-temurin:17-jre
WORKDIR /app

# Repertoire de donnees (base SQLite + fichiers televerses).
# NB : pas d'instruction VOLUME ici (non supportee par Railway).
# Pour persister les donnees, monter un "Railway Volume" sur /app/data.
RUN mkdir -p /app/data/uploads

# Copie du JAR construit a l'etape precedente
COPY --from=build /app/target/*.jar app.jar

# Le stockage et la base pointent vers le volume persistant (valeurs par
# defaut, surchargeables par les variables d'environnement de l'hebergeur).
ENV STORAGE_LOCATION=/app/data/uploads
ENV DB_URL=jdbc:sqlite:/app/data/livrables.db

# Le port est fourni par l'hebergeur via la variable PORT (Render, Railway...).
# L'application lit ${PORT:8080}, donc 8080 par defaut en local.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
