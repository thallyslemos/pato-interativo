@echo off
setlocal
set "JAR=%~dp0dist\pato-interativo.jar"
if not exist "%JAR%" (
  echo JAR ausente. No Git, execute Compilar.ps1. No pacote portatil, extraia o ZIP completo.
  pause
  exit /b 1
)
set "FLIGHT_JAVA=%~dp0runtime\bin\java.exe"
if exist "%FLIGHT_JAVA%" goto run
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "FLIGHT_JAVA=%JAVA_HOME%\bin\java.exe"
if exist "%FLIGHT_JAVA%" goto run
for /d %%D in ("%LOCALAPPDATA%\IHM-MPU6050\tools\jdk-*") do if exist "%%~fD\bin\java.exe" set "FLIGHT_JAVA=%%~fD\bin\java.exe"
if exist "%FLIGHT_JAVA%" goto run
where java.exe >nul 2>nul
if errorlevel 1 (
  echo Java 17 ou superior precisa estar disponivel para executar.
  pause
  exit /b 1
)
set "FLIGHT_JAVA=java.exe"
:run
"%FLIGHT_JAVA%" -cp "%JAR%" br.com.mpu6050.DuckApp %*
set "FLIGHT_EXIT=%errorlevel%"
if not "%FLIGHT_EXIT%"=="0" pause
exit /b %FLIGHT_EXIT%
