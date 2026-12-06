
@echo off
setlocal EnableExtensions
title SmartVolt - Iniciar servicios
cd /d "%~dp0"

echo.
echo ==========================================
echo       SMARTVOLT - INICIAR SISTEMA
echo ==========================================
echo.

REM Comprobar Docker instalado
where docker >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker no esta instalado o no esta en PATH.
    pause
    exit /b 1
)

REM Comprobar Docker Desktop / motor
echo [1/5] Comprobando Docker...
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta iniciado.
    echo Abre Docker Desktop, espera a que arranque y vuelve a ejecutar.
    pause
    exit /b 1
)
echo [OK] Docker esta funcionando.

REM Comprobar puerto 5433 (PostgreSQL de Docker)
set "POSTGRES_ID="
for /f "delims=" %%i in ('docker compose ps -q postgres 2^>nul') do set "POSTGRES_ID=%%i"

if not defined POSTGRES_ID (
    echo.
    echo [2/5] Comprobando puerto 5433...
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 5433 -State Listen -ErrorAction SilentlyContinue) { exit 1 } else { exit 0 }"
    if errorlevel 1 (
        echo [ERROR] El puerto 5433 esta ocupado por otro servicio.
        echo Libera el puerto 5433 o modifica el puerto local en docker-compose.yml.
        pause
        exit /b 1
    )
    echo [OK] Puerto 5433 disponible.
) else (
    echo [2/5] Ya existe un contenedor PostgreSQL del proyecto.
)

REM Validar configuracion Compose
echo.
echo [3/5] Validando Docker Compose...
docker compose config --quiet
if errorlevel 1 (
    echo [ERROR] Hay un problema en docker-compose.yml.
    pause
    exit /b 1
)
echo [OK] Configuracion de Docker Compose valida.

REM Construir e iniciar servicios
echo.
echo [4/5] Construyendo e iniciando PostgreSQL y Backend SmartVolt...
docker compose up --build -d
if errorlevel 1 (
    echo [ERROR] No se pudieron iniciar los servicios.
    echo Ejecuta estado.bat y revisa los registros.
    pause
    exit /b 1
)

echo Abriendo otra terminal para mostrar los registros del backend...
start "SmartVolt - Registros Backend" cmd /k "docker compose logs --follow backend"

REM Esperar a que el backend responda
echo.
echo [5/5] Esperando a que el Backend responda...

set /a INTENTOS=0

:ESPERAR_BACKEND
set /a INTENTOS+=1

powershell -NoProfile -Command "try { $r = Invoke-WebRequest -Uri 'http://localhost:8080/api/v1/asistencia/marcas/trabajador/2' -UseBasicParsing -TimeoutSec 3; if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 500) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>&1

if not errorlevel 1 goto BACKEND_LISTO

if %INTENTOS% GEQ 60 (
    echo [AVISO] El backend todavia se esta iniciando.
    echo Consulta los registros con: docker compose logs backend
    pause
    exit /b 1
)

timeout /t 2 /nobreak >nul
goto ESPERAR_BACKEND

:BACKEND_LISTO
echo.
echo ==========================================
echo       SMARTVOLT ESTA FUNCIONANDO
echo ==========================================
echo.
echo PostgreSQL: localhost:5433 (BD: smartvolt, User: smartvolt)
echo Backend:    http://localhost:8080
echo API Marca:  http://localhost:8080/api/v1/asistencia/marcas/trabajador/2
echo.
echo Los contenedores continuan ejecutandose en segundo plano.
echo.

start "" "http://localhost:8080/api/v1/asistencia/marcas/trabajador/2"

pause
exit /b 0
