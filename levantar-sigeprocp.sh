#!/usr/bin/env bash
#
# Orquestador de arranque local para SIGEPROCP (Ubuntu).
# Asume que ya estan instalados: OpenJDK 21, Node.js, Docker Engine y Git
# (ver "Manual de Instalacion de Software Utilizado").
#
# Levanta: Postgres + Keycloak (Docker) -> backend (Spring Boot) -> frontend (Vue)
#
# Uso: ./levantar-sigeprocp.sh
# Para detener todo: ./levantar-sigeprocp.sh stop

set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$SCRIPT_DIR"
FRONTEND_DIR="$(cd "$SCRIPT_DIR/.." 2>/dev/null && pwd)/SistemaPosgrado-Frontend"
JAR_NAME="securityapi-0.0.1-SNAPSHOT.jar"

BACKEND_PID_FILE="$BACKEND_DIR/backend.pid"
BACKEND_LOG_FILE="$BACKEND_DIR/backend.log"
FRONTEND_PID_FILE="$FRONTEND_DIR/frontend.pid"
FRONTEND_LOG_FILE="$FRONTEND_DIR/frontend.log"

log()  { echo "[$1] $2"; }
fail() { echo "[ERROR] $1" >&2; exit 1; }

detener_todo() {
    echo "============================================================"
    echo " Deteniendo SIGEPROCP"
    echo "============================================================"

    if [ -f "$BACKEND_PID_FILE" ]; then
        PID="$(cat "$BACKEND_PID_FILE")"
        if kill -0 "$PID" 2>/dev/null; then
            kill "$PID" && echo "Backend detenido (PID $PID)."
        fi
        rm -f "$BACKEND_PID_FILE"
    fi

    if [ -f "$FRONTEND_PID_FILE" ]; then
        PID="$(cat "$FRONTEND_PID_FILE")"
        if kill -0 "$PID" 2>/dev/null; then
            kill "$PID" && echo "Frontend detenido (PID $PID)."
        fi
        rm -f "$FRONTEND_PID_FILE"
    fi

    (cd "$BACKEND_DIR" && docker compose down)
    echo "Contenedores detenidos."
    exit 0
}

if [ "${1:-}" = "stop" ]; then
    detener_todo
fi

echo "============================================================"
echo " SIGEPROCP - arranque del entorno local"
echo "============================================================"
echo

# --- 0) Verificar herramientas necesarias ---
command -v java >/dev/null 2>&1 || fail 'No se encontro "java". Instala OpenJDK 21 primero.'
command -v node >/dev/null 2>&1 || fail 'No se encontro "node". Instala Node.js primero.'
command -v npm  >/dev/null 2>&1 || fail 'No se encontro "npm". Instala Node.js primero.'
command -v docker >/dev/null 2>&1 || fail 'No se encontro "docker". Instala Docker Engine primero.'
docker compose version >/dev/null 2>&1 || fail 'No se encontro el plugin "docker compose". Instala docker-compose-plugin.'

[ -f "$BACKEND_DIR/docker-compose.yml" ] || fail "No se encontro docker-compose.yml en $BACKEND_DIR."
[ -d "$FRONTEND_DIR" ] || fail "No se encontro la carpeta del frontend en $FRONTEND_DIR (deberia ser hermana de spring_test)."

# --- 1) Verificar que Docker Engine este activo ---
log "1/6" "Verificando Docker Engine..."
if ! docker info >/dev/null 2>&1; then
    echo "        Docker Engine no esta activo. Intentando iniciarlo (sudo systemctl start docker)..."
    sudo systemctl start docker || fail "No se pudo iniciar Docker Engine. Revisa: sudo systemctl status docker"
    sleep 2
    docker info >/dev/null 2>&1 || fail "Docker Engine sigue sin responder tras iniciarlo."
fi
echo "        Docker Engine esta activo."
echo

# --- 2) Levantar Postgres + Keycloak ---
log "2/6" "Levantando contenedores (Postgres + Keycloak)..."
(cd "$BACKEND_DIR" && docker compose up -d) || fail '"docker compose up -d" fallo.'
echo

# --- 3) Esperar a que Keycloak responda ---
log "3/6" "Esperando a que Keycloak este listo (puede tardar ~15-30s)..."
intentos=0
KC_LISTO=0
while [ "$intentos" -lt 24 ]; do
    intentos=$((intentos + 1))
    STATUS="$(curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/realms/proyect-realm 2>/dev/null || echo 000)"
    if [ "$STATUS" = "200" ]; then
        KC_LISTO=1
        break
    fi
    sleep 5
done
if [ "$KC_LISTO" = "1" ]; then
    echo "        Keycloak responde en http://localhost:8080"
else
    echo "[AVISO] Keycloak no respondio tras 2 minutos. Continuando de todas formas..."
fi
echo

# --- 4) Crear el schema de la app si no existe ---
log "4/6" "Verificando/creando app_schema en Postgres..."
docker exec postgres_db psql -U postgres -d proyecto_db -c "CREATE SCHEMA IF NOT EXISTS app_schema;" >/dev/null 2>&1
echo "        Listo."
echo

# --- 5) Compilar y arrancar el backend ---
log "5/6" "Compilando el backend (gradlew build)..."
(
    cd "$BACKEND_DIR" || exit 1
    chmod +x gradlew
    ./gradlew build -x test -q
) || fail "Fallo la compilacion del backend."
echo "        Compilacion OK. Arrancando el backend en segundo plano..."
(
    cd "$BACKEND_DIR" || exit 1
    nohup java -jar "build/libs/$JAR_NAME" --spring.profiles.active=local > "$BACKEND_LOG_FILE" 2>&1 &
    echo $! > "$BACKEND_PID_FILE"
)
echo "        Backend arrancado (PID $(cat "$BACKEND_PID_FILE")). Log: $BACKEND_LOG_FILE"
echo

# --- 6) Instalar dependencias (si hace falta) y arrancar el frontend ---
log "6/6" "Preparando el frontend..."
if [ ! -d "$FRONTEND_DIR/node_modules" ]; then
    echo "        Instalando dependencias de npm (primera vez, puede tardar unos minutos)..."
    (cd "$FRONTEND_DIR" && npm install) || fail "Fallo npm install."
fi
echo "        Arrancando el frontend en segundo plano..."
(
    cd "$FRONTEND_DIR" || exit 1
    nohup npm run serve > "$FRONTEND_LOG_FILE" 2>&1 &
    echo $! > "$FRONTEND_PID_FILE"
)
echo "        Frontend arrancado (PID $(cat "$FRONTEND_PID_FILE")). Log: $FRONTEND_LOG_FILE"
echo

echo "============================================================"
echo " Todo arrancado. Direcciones utiles:"
echo "  - Frontend:          http://localhost:8081"
echo "  - Backend API:       http://localhost:9090/API/UCE/Posgrado"
echo "  - Keycloak admin:    http://localhost:8080  (admin / admin)"
echo
echo " Backend y frontend quedaron corriendo en segundo plano."
echo " Ver logs:   tail -f $BACKEND_LOG_FILE"
echo "             tail -f $FRONTEND_LOG_FILE"
echo " Detener todo (backend, frontend y contenedores):"
echo "             $0 stop"
echo "============================================================"
