@echo off
setlocal
title SmartVolt - Detener servicios
cd /d "%~dp0"

echo.
echo ==========================================
echo       DETENIENDO SMARTVOLT
echo ==========================================
echo.

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta disponible.
    pause
    exit /b 1
)

docker compose down

if errorlevel 1 (
    echo [ERROR] No se pudieron detener los servicios.
    pause
    exit /b 1
)

echo.
echo [OK] Servicios detenidos.
echo [OK] Los datos de PostgreSQL se conservaron en el volumen postgres_data.
echo.
pause
