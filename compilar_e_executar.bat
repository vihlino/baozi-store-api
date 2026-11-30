@echo off
REM =====================================================================
REM  Baozi Store API - compila (com testes) e executa a API no Windows
REM  1) Procura um JDK 17+ (JAVA_HOME, PATH, %USERPROFILE%\.jdks, IntelliJ);
REM     se nao houver, baixa o Eclipse Temurin 21 (OpenJDK oficial).
REM  2) Usa o Maven do sistema ou o Maven embutido no IntelliJ IDEA.
REM =====================================================================
setlocal EnableExtensions EnableDelayedExpansion
title Baozi Store API
cd /d "%~dp0"
if not exist logs mkdir logs

REM ---------- Localiza o IntelliJ IDEA ----------
set "IDEA_HOME="
for /d %%D in ("%ProgramFiles%\JetBrains\IntelliJ IDEA*") do set "IDEA_HOME=%%~fD"
if not defined IDEA_HOME for /d %%D in ("%LOCALAPPDATA%\Programs\IntelliJ IDEA*") do set "IDEA_HOME=%%~fD"
if not defined IDEA_HOME for /d %%D in ("%LOCALAPPDATA%\JetBrains\Toolbox\apps\*") do (
    for /d %%E in ("%%~fD\*") do if exist "%%~fE\plugins\maven" set "IDEA_HOME=%%~fE"
)

REM ---------- JDK (precisa de javac) ----------
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" goto java_ok
set "JAVA_HOME="
for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JAVA_HOME (
    for %%P in ("%%~dpJ..") do set "JAVA_HOME=%%~fP"
)
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" goto java_ok
set "JAVA_HOME="
for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%~fD\bin\javac.exe" set "JAVA_HOME=%%~fD"
if defined JAVA_HOME goto java_ok
if defined IDEA_HOME if exist "%IDEA_HOME%\jbr\bin\javac.exe" set "JAVA_HOME=%IDEA_HOME%\jbr"
if defined JAVA_HOME goto java_ok

echo JDK nao encontrado. Baixando o Eclipse Temurin 21 (OpenJDK) da Adoptium...
if not exist "%USERPROFILE%\.jdks" mkdir "%USERPROFILE%\.jdks"
curl.exe -L --fail -o "%USERPROFILE%\.jdks\temurin21.zip" "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse" > logs\jdk_download.log 2>&1
if errorlevel 1 (
    echo [ERRO] Nao foi possivel baixar o JDK. Veja logs\jdk_download.log
    echo JDK_FALHOU> logs\status.txt
    pause
    exit /b 1
)
tar -xf "%USERPROFILE%\.jdks\temurin21.zip" -C "%USERPROFILE%\.jdks" >> logs\jdk_download.log 2>&1
del "%USERPROFILE%\.jdks\temurin21.zip"
for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%~fD\bin\javac.exe" set "JAVA_HOME=%%~fD"
if not defined JAVA_HOME (
    echo [ERRO] JDK nao encontrado apos o download.
    echo JDK_FALHOU> logs\status.txt
    pause
    exit /b 1
)
:java_ok
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM ---------- Maven ----------
set "MVN="
for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do if not defined MVN set "MVN=%%~fM"
if not defined MVN if defined IDEA_HOME if exist "%IDEA_HOME%\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" set "MVN=%IDEA_HOME%\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
if not defined MVN if defined IDEA_HOME if exist "%IDEA_HOME%\plugins\maven\lib\maven3\bin\mvn.cmd" set "MVN=%IDEA_HOME%\plugins\maven\lib\maven3\bin\mvn.cmd"
if not defined MVN (
    echo [ERRO] Maven nao encontrado. Instale o Maven ou o IntelliJ IDEA.
    echo MAVEN_FALHOU> logs\status.txt
    pause
    exit /b 1
)

(
  echo Data: %DATE% %TIME%
  echo Pasta: %CD%
  echo IDEA_HOME=%IDEA_HOME%
  echo JAVA_HOME=%JAVA_HOME%
  echo MVN=%MVN%
  "%JAVA_HOME%\bin\java.exe" -version 2>&1
) > logs\ambiente.log 2>&1
type logs\ambiente.log

echo.
echo === [1/2] Compilando e executando testes automatizados (mvn clean package) ===
echo     Log completo em logs\build.log - a primeira vez pode levar alguns minutos.
echo BUILD_EM_ANDAMENTO> logs\status.txt
call "%MVN%" -B clean package > logs\build.log 2>&1
if errorlevel 1 (
    echo [ERRO] Falha na compilacao/testes. Veja logs\build.log
    echo BUILD_FALHOU> logs\status.txt
    pause
    exit /b 1
)
echo BUILD_OK> logs\status.txt
findstr /C:"Tests run:" /C:"BUILD SUCCESS" logs\build.log

echo.
echo === [2/2] Iniciando a API em http://localhost:8080 (feche esta janela para parar) ===
echo API_INICIANDO>> logs\status.txt
"%JAVA_HOME%\bin\java.exe" -Dfile.encoding=UTF-8 -jar target\baozi-store-api.jar
echo.
echo A API foi encerrada.
pause
