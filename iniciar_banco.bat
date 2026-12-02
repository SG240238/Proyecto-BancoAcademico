@echo off
rem ---------------------------------------------------------------------
rem  iniciar_banco.bat  ->  Doble clic para encender el proyecto
rem  Llama a iniciar_banco.ps1 saltando la politica de ejecucion de
rem  PowerShell, para que funcione con doble clic.
rem ---------------------------------------------------------------------
chcp 65001 >nul
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0iniciar_banco.ps1"
echo.
echo  Tomcat se esta iniciando. En unos segundos abre en el navegador:
echo      http://localhost:8080/BancoAcademico/
echo.
echo  Login:  admin / admin123   ^|   cajero / cajero123   ^|   clienteA / cliente123
echo.
pause
