@echo off
REM ===========================================================================
REM  Lancement de la plateforme de depot de livrables (backend Spring Boot)
REM  Utilise le Maven extrait dans ..\tools et le JDK present sur la machine.
REM ===========================================================================

setlocal

REM --- Maven local (extrait depuis l'archive) ---
set "MVN=%~dp0..\tools\apache-maven-3.9.9\bin\mvn.cmd"

if not exist "%MVN%" (
    echo [ERREUR] Maven introuvable : %MVN%
    echo Verifiez que le dossier tools\apache-maven-3.9.9 existe.
    exit /b 1
)

echo === Compilation et demarrage du serveur sur http://localhost:8080 ===
call "%MVN%" -f "%~dp0pom.xml" spring-boot:run

endlocal
