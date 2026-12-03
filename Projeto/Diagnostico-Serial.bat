@echo off
call "%~dp0Executar.bat" --diagnostico %*
exit /b %errorlevel%
