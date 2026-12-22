@echo off
rem ---------------------------------------------------------------
rem  Petit "Maven Wrapper" : telecharge Maven automatiquement la
rem  premiere fois (dans %USERPROFILE%\.m2\wrapper), puis l'execute.
rem  Utilisation : mvnw.cmd spring-boot:run
rem ---------------------------------------------------------------
setlocal
set "MVN_VERSION=3.9.9"
set "MVN_DIR=%USERPROFILE%\.m2\wrapper"
set "MVN_HOME=%MVN_DIR%\apache-maven-%MVN_VERSION%"
set "MVN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip"

if exist "%MVN_HOME%\bin\mvn.cmd" goto lancer

echo Telechargement de Maven %MVN_VERSION% - une seule fois, patience...
if not exist "%MVN_DIR%" mkdir "%MVN_DIR%"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $z=Join-Path $env:TEMP 'maven-evenuc.zip'; Invoke-WebRequest -Uri '%MVN_URL%' -OutFile $z; Expand-Archive -Path $z -DestinationPath '%MVN_DIR%' -Force; Remove-Item $z"
if not exist "%MVN_HOME%\bin\mvn.cmd" (
    echo ERREUR : le telechargement de Maven a echoue. Verifie ta connexion Internet.
    exit /b 1
)

:lancer
call "%MVN_HOME%\bin\mvn.cmd" %*
