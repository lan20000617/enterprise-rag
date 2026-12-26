#!/bin/sh
set -eu
umask 077

TS_STATE_DIR="${TS_STATE_DIR:-/tmp/tailscale}"
TS_SOCKET="${TS_SOCKET:-$TS_STATE_DIR/tailscaled.sock}"
TS_HOSTNAME="${TS_HOSTNAME:-enterprise-rag}"
TS_PROXY_HOST="${TS_PROXY_HOST:-127.0.0.1}"
TS_PROXY_PORT="${TS_PROXY_PORT:-1055}"
TS_PROXY_LISTEN="${TS_PROXY_HOST}:${TS_PROXY_PORT}"
TS_AUTH_TIMEOUT="${TS_AUTH_TIMEOUT:-60s}"

TAILSCALED_PID=""
APP_PID=""
UP_PID=""
STOPPING=0

log() {
    echo "[entrypoint] $*" >&2
}

cleanup() {
    if [ -n "$UP_PID" ] && kill -0 "$UP_PID" 2>/dev/null; then
        kill -TERM "$UP_PID" 2>/dev/null || true
        wait "$UP_PID" 2>/dev/null || true
    fi
    if [ -n "$APP_PID" ] && kill -0 "$APP_PID" 2>/dev/null; then
        kill -TERM "$APP_PID" 2>/dev/null || true
        wait "$APP_PID" 2>/dev/null || true
    fi
    if [ -S "$TS_SOCKET" ]; then
        tailscale --socket="$TS_SOCKET" logout >/dev/null 2>&1 || true
    fi
    if [ -n "$TAILSCALED_PID" ] && kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        kill -TERM "$TAILSCALED_PID" 2>/dev/null || true
        wait "$TAILSCALED_PID" 2>/dev/null || true
    fi
}

on_term() {
    STOPPING=1
    log "received termination signal, shutting down"
    if [ -n "$UP_PID" ] && kill -0 "$UP_PID" 2>/dev/null; then
        kill -TERM "$UP_PID" 2>/dev/null || true
    fi
    if [ -n "$APP_PID" ] && kill -0 "$APP_PID" 2>/dev/null; then
        kill -TERM "$APP_PID" 2>/dev/null || true
    fi
}

trap cleanup EXIT
trap on_term TERM INT

if [ -z "${TS_AUTHKEY:-}" ]; then
    log "TS_AUTHKEY is required"
    exit 1
fi

mkdir -p "$TS_STATE_DIR"
chmod 700 "$TS_STATE_DIR"

log "starting tailscaled in userspace networking mode"
# When both proxy flags use the same address, tailscaled multiplexes
# SOCKS5 and HTTP proxy connections on a single listener.
tailscaled \
    --tun=userspace-networking \
    --state=mem: \
    --statedir="$TS_STATE_DIR" \
    --socket="$TS_SOCKET" \
    --port=0 \
    --socks5-server="$TS_PROXY_LISTEN" \
    --outbound-http-proxy-listen="$TS_PROXY_LISTEN" &
TAILSCALED_PID=$!

waited=0
while [ ! -S "$TS_SOCKET" ]; do
    if [ "$STOPPING" -eq 1 ]; then
        exit 143
    fi
    if ! kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        log "tailscaled exited before creating its socket"
        exit 1
    fi
    waited=$((waited + 1))
    if [ "$waited" -ge 30 ]; then
        log "timed out waiting for tailscaled socket"
        exit 1
    fi
    sleep 1
done

if [ "$STOPPING" -eq 1 ]; then
    exit 143
fi

log "authenticating ephemeral Tailscale node"
tailscale --socket="$TS_SOCKET" up \
    --auth-key="$TS_AUTHKEY" \
    --hostname="$TS_HOSTNAME" \
    --accept-routes=false \
    --accept-dns=false \
    --timeout="$TS_AUTH_TIMEOUT" &
UP_PID=$!

if wait "$UP_PID"; then
    UP_STATUS=0
else
    UP_STATUS=$?
fi
UP_PID=""

if [ "$STOPPING" -eq 1 ]; then
    exit 143
fi
if [ "$UP_STATUS" -ne 0 ]; then
    log "Tailscale authentication/startup failed with exit code ${UP_STATUS}; not starting Spring Boot"
    exit "$UP_STATUS"
fi

# MySQL Connector/J reads SOCKS settings from the JDBC URL properties.
# Append them if they are not already present in DB_URL.
SOCKS_PARAMS="socksProxyHost=${TS_PROXY_HOST}&socksProxyPort=${TS_PROXY_PORT}&socksProxyRemoteDns=true"
if [ -n "${DB_URL:-}" ]; then
    case "$DB_URL" in
        *socksProxyHost=*) ;;
        *\?|*\&) export DB_URL="${DB_URL}${SOCKS_PARAMS}" ;;
        *\?*) export DB_URL="${DB_URL}&${SOCKS_PARAMS}" ;;
        *) export DB_URL="${DB_URL}?${SOCKS_PARAMS}" ;;
    esac
fi

log "starting Spring Boot on port ${PORT:-8080}"
java $JAVA_OPTS \
    -Dhttp.proxyHost="$TS_PROXY_HOST" -Dhttp.proxyPort="$TS_PROXY_PORT" \
    -Dhttps.proxyHost="$TS_PROXY_HOST" -Dhttps.proxyPort="$TS_PROXY_PORT" \
    -Dserver.port="${PORT:-8080}" \
    -jar /app/app.jar "$@" &
APP_PID=$!

EXIT_CODE=0
while :; do
    if [ "$STOPPING" -eq 1 ]; then
        EXIT_CODE=143
        break
    fi
    if ! kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        log "tailscaled exited unexpectedly; shutting down Spring Boot"
        EXIT_CODE=1
        break
    fi
    if ! kill -0 "$APP_PID" 2>/dev/null; then
        if wait "$APP_PID"; then
            EXIT_CODE=0
        else
            EXIT_CODE=$?
        fi
        log "Spring Boot exited with code ${EXIT_CODE}"
        break
    fi
    sleep 1
done

exit "$EXIT_CODE"
