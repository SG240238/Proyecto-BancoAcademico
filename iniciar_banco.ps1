<#
    iniciar_banco.ps1
    ---------------------------------------------------------------------
    Arranca Apache Tomcat para el proyecto "Banco Académico".

    ¿Por qué un script y no startup.bat?
    En Windows NO se puede definir una variable de entorno VACÍA desde cmd
    ni PowerShell ($env:BANCO_DB_PASSWORD='' la elimina), y MySQL usa root
    SIN contraseña. Por eso se arranca con ProcessStartInfo, que sí puede
    pasar BANCO_DB_PASSWORD="".

    Este script es AUTOCONTENIDO: la primera vez prepara una carpeta de
    trabajo (tomcat_base) junto al proyecto, copia la configuración de
    Tomcat y despliega el WAR BancoAcademico.war.

    Uso:
      Doble clic en iniciar_banco.bat  (recomendado)
      o:  powershell -ExecutionPolicy Bypass -File .\iniciar_banco.ps1
    ---------------------------------------------------------------------
#>
param(
    [string]$TomcatHome = "C:\tomcat\apache-tomcat-10.1.62",
    [string]$TomcatBase = ""
)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

if ([string]::IsNullOrWhiteSpace($TomcatBase)) {
    $TomcatBase = Join-Path $scriptDir "tomcat_base"
}

# --- 1. Preparar la carpeta de trabajo (solo la primera vez) ---
if (-not (Test-Path (Join-Path $TomcatBase "conf\server.xml"))) {
    Write-Host "Preparando carpeta de trabajo de Tomcat en: $TomcatBase"
    New-Item -ItemType Directory -Path $TomcatBase -Force | Out-Null
    Copy-Item (Join-Path $TomcatHome "conf") (Join-Path $TomcatBase "conf") -Recurse -Force
    foreach ($carpeta in @("logs", "temp", "webapps", "work")) {
        New-Item -ItemType Directory -Path (Join-Path $TomcatBase $carpeta) -Force | Out-Null
    }
}

# --- 2. Desplegar el WAR si todavía no está ---
$warDestino = Join-Path $TomcatBase "webapps\BancoAcademico.war"
$warOrigen = Join-Path $scriptDir "BancoAcademico.war"
if ((Test-Path $warOrigen) -and (-not (Test-Path $warDestino))) {
    Copy-Item $warOrigen $warDestino -Force
    Write-Host "WAR desplegado en: $warDestino"
}

# --- 3. Arrancar Tomcat con la contraseña de MySQL vacía ---
$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = "cmd.exe"
$psi.Arguments = "/k `"`"$TomcatHome\bin\catalina.bat`" run`""
$psi.WorkingDirectory = "$TomcatHome\bin"
$psi.UseShellExecute = $false

$psi.EnvironmentVariables["CATALINA_HOME"] = $TomcatHome
$psi.EnvironmentVariables["CATALINA_BASE"] = $TomcatBase
$psi.EnvironmentVariables["BANCO_DB_URL"] = "jdbc:mysql://localhost:3306/banco_academico_db?useSSL=false&serverTimezone=UTC"
$psi.EnvironmentVariables["BANCO_DB_USER"] = "root"
$psi.EnvironmentVariables["BANCO_DB_PASSWORD"] = ""

$proceso = [System.Diagnostics.Process]::Start($psi)

Write-Host ""
Write-Host "Tomcat iniciando (PID $($proceso.Id))..."
Write-Host "Aplicación:  http://localhost:8080/BancoAcademico/"
Write-Host "Login:       admin / admin123  |  cajero / cajero123  |  clienteA / cliente123"
Write-Host ""
