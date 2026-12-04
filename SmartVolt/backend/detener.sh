#!/usr/bin/env bash

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
cd "$PROJECT_ROOT"

pausar() {
    if [[ -t 0 ]]; then
        read -r -p "Presiona Enter para cerrar..." _
    fi
}

fallar() {
    printf '\n[ERROR] %s\n' "$1"
    pausar
    exit 1
}

printf '\n==========================================\n'
printf '       DETENIENDO SMARTVOLT\n'
printf '==========================================\n\n'

if ! command -v docker >/dev/null 2>&1 || ! docker info >/dev/null 2>&1; then
    fallar "Docker Desktop no está disponible."
fi

if ! docker compose down; then
    fallar "No se pudieron detener los servicios."
fi

printf '\n[OK] Servicios detenidos.\n'
printf '[OK] Los datos de PostgreSQL se conservaron en el volumen postgres_data.\n\n'
pausar
