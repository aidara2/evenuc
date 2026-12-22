@echo off
rem Double-clique sur ce fichier pour demarrer l'API sur http://localhost:8080
cd /d "%~dp0"
if not exist ".env" (
    echo ERREUR : le fichier .env est absent. Copie .env.example sous le nom .env
    pause
    exit /b 1
)
call mvnw.cmd spring-boot:run
pause
