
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

abrir_terminal_logs_backend() {
    if ! command -v osascript >/dev/null 2>&1; then
        printf '[AVISO] No se encontró osascript. Puedes ver los logs con: docker compose logs -f backend\n'
        return
    fi

    if ! osascript - "$PROJECT_ROOT" <<'APPLESCRIPT'
on run argv
    set projectPath to item 1 of argv
    set shellCommand to "cd " & quoted form of projectPath & " && docker compose logs --follow backend"
    tell application "Terminal"
        do script shellCommand
        activate
    end tell
end run
APPLESCRIPT
    then
        printf '[AVISO] No se pudo abrir Terminal automáticamente. Puedes ver los logs con: docker compose logs -f backend\n'
    fi
}

printf '\n==========================================\n'
printf '       SMARTVOLT - INICIAR SISTEMA\n'
printf '==========================================\n\n'

if ! command -v docker >/dev/null 2>&1; then
    fallar "Docker no está instalado o no está disponible en PATH."
fi

printf '[1/5] Comprobando Docker...\n'
if ! docker info >/dev/null 2>&1; then
    fallar "Docker Desktop no está iniciado. Ábrelo, espera a que arranque e inténtalo otra vez."
fi
printf '[OK] Docker está funcionando.\n'

POSTGRES_CONTAINER="$(docker compose ps -q postgres 2>/dev/null || true)"

if [[ -z "$POSTGRES_CONTAINER" ]]; then
    printf '\n[2/5] Comprobando el puerto 5433...\n'

    if command -v lsof >/dev/null 2>&1; then
        PROCESO_PUERTO="$(lsof -nP -iTCP:5433 -sTCP:LISTEN 2>/dev/null || true)"

        if [[ -n "$PROCESO_PUERTO" ]]; then
            printf '%s\n' "$PROCESO_PUERTO"
            printf 'Detén el servicio que utiliza el puerto 5433 y vuelve a ejecutar el script.\n'
            fallar "El puerto 5433 está ocupado y Docker no puede publicar PostgreSQL."
        fi
    fi

    printf '[OK] Puerto 5433 disponible.\n'
else
    printf '[2/5] Ya existe un contenedor PostgreSQL del proyecto.\n'
fi

printf '\n[3/5] Validando Docker Compose...\n'
if ! docker compose config --quiet; then
    fallar "Hay un problema en docker-compose.yml."
fi
printf '[OK] Configuración válida.\n'

printf '\n[4/5] Construyendo e iniciando PostgreSQL y backend...\n'
if ! docker compose up --build -d; then
    printf '\nÚltimos registros de Docker Compose:\n'
    docker compose logs --tail=80 || true
    fallar "No se pudieron iniciar los servicios."
fi

printf '\nAbriendo otra terminal para mostrar los registros del backend...\n'
abrir_terminal_logs_backend

printf '\n[5/5] Esperando a que el backend responda...\n'
BACKEND_LISTO=false

for ((intento = 1; intento <= 60; intento++)); do
    if curl --silent --show-error --fail --output /dev/null --max-time 3 \
        http://localhost:8080/api/v1/asistencia/marcas/trabajador/2 2>/dev/null; then
        BACKEND_LISTO=true
        break
    fi
    sleep 2
done

if [[ "$BACKEND_LISTO" != true ]]; then
    docker compose logs --tail=100 backend || true
    fallar "El backend todavía no responde. Revisa los registros anteriores."
fi

printf '\n==========================================\n'
printf '       SMARTVOLT ESTÁ FUNCIONANDO\n'
printf '==========================================\n'
printf 'PostgreSQL: localhost:5433 (BD: smartvolt)\n'
printf 'Backend:    http://localhost:8080\n'
printf 'API Marca:  http://localhost:8080/api/v1/asistencia/marcas/trabajador/2\n'
printf 'Los contenedores continúan ejecutándose.\n\n'

if command -v open >/dev/null 2>&1; then
    open http://localhost:8080/api/v1/asistencia/marcas/trabajador/2 || true
fi

pausar
