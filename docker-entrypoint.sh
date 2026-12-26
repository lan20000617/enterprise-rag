#!/bin/sh
set -eu
umask 077

TS_STATE_DIR="${TS_STATE_DIR:-/tmp/tailscale}"
TS_STATE_FILE="${TS_STATE_FILE:-$TS_STATE_DIR/tailscaled.state}"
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
    log "cleaning up processes"

    if [ -n "$UP_PID" ] && kill -0 "$UP_PID" 2>/dev/null; then
        kill -TERM "$UP_PID" 2>/dev/null || true
        wait "$UP_PID" 2>/dev/null || true
    fi

    if [ -n "$APP_PID" ] && kill -0 "$APP_PID" 2>/dev/null; then
        kill -TERM "$APP_PID" 2>/dev/null || true
        wait "$APP_PID" 2>/dev/null || true
    fi

    # 不主动注销 Tailscale 节点，保留身份状态

    if [ -n "$TAILSCALED_PID" ] && kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        kill -TERM "$TAILSCALED_PID" 2>/dev/null || true
        wait "$TAILSCALED_PID" 2>/dev/null || true
    fi

    log "cleanup completed"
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

# 1. 检查认证密钥
if [ -z "${TS_AUTHKEY:-}" ]; then
    log "ERROR: TS_AUTHKEY is required"
    exit 1
fi

# 2. 准备 Tailscale 运行目录
mkdir -p "$TS_STATE_DIR"
chmod 700 "$TS_STATE_DIR"

log "starting tailscaled in userspace networking mode"

# 3. 启动 Tailscale 守护进程
tailscaled \
    --tun=userspace-networking \
    --state="$TS_STATE_FILE" \
    --statedir="$TS_STATE_DIR" \
    --socket="$TS_SOCKET" \
    --port=0 \
    --socks5-server="$TS_PROXY_LISTEN" \
    --outbound-http-proxy-listen="$TS_PROXY_LISTEN" &

TAILSCALED_PID=$!

# 4. 等待 Socket 创建
waited=0

while [ ! -S "$TS_SOCKET" ]; do
    if [ "$STOPPING" -eq 1 ]; then
        exit 143
    fi

    if ! kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        log "ERROR: tailscaled exited before creating its socket"
        exit 1
    fi

    waited=$((waited + 1))

    if [ "$waited" -ge 30 ]; then
        log "ERROR: timed out waiting for tailscaled socket"
        exit 1
    fi

    sleep 1
done

if [ "$STOPPING" -eq 1 ]; then
    exit 143
fi

log "tailscaled socket is ready"

# 5. Tailscale 身份认证
log "authenticating Tailscale node"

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

log "tailscale up finished with exit code ${UP_STATUS}"

if [ "$STOPPING" -eq 1 ]; then
    exit 143
fi

if [ "$UP_STATUS" -ne 0 ]; then
    log "ERROR: Tailscale authentication/startup failed"
    exit "$UP_STATUS"
fi

log "Tailscale authentication succeeded"

# 认证成功后不再让 Spring Boot 进程继承认证密钥
unset TS_AUTHKEY

# 6. 配置 MySQL SOCKS5 代理
SOCKS_PARAMS="socksProxyHost=${TS_PROXY_HOST}&socksProxyPort=${TS_PROXY_PORT}&socksProxyRemoteDns=true"

if [ -n "${DB_URL:-}" ]; then
    case "$DB_URL" in
        *socksProxyHost=*)
            ;;
        *\?*|*\&*)
            export DB_URL="${DB_URL}&${SOCKS_PARAMS}"
            ;;
        *)
            export DB_URL="${DB_URL}?${SOCKS_PARAMS}"
            ;;
    esac

    log "MySQL SOCKS5 proxy parameters configured"
else
    log "WARNING: DB_URL is empty"
fi

# 7. 映射 Spring Boot 标准数据源环境变量
if [ -n "${DB_URL:-}" ]; then
    export SPRING_DATASOURCE_URL="$DB_URL"
fi

if [ -n "${DB_USERNAME:-}" ]; then
    export SPRING_DATASOURCE_USERNAME="$DB_USERNAME"
fi

if [ -n "${DB_PASSWORD:-}" ]; then
    export SPRING_DATASOURCE_PASSWORD="$DB_PASSWORD"
fi

log "Spring Boot datasource environment variables configured"

# 8. 检查运行配置
log "Spring Boot configuration:"
log "PORT=${PORT:-8080}"
log "DB_URL is configured: $([ -n "${DB_URL:-}" ] && echo yes || echo no)"
log "JWT_SECRET is configured: $([ -n "${JWT_SECRET:-}" ] && echo yes || echo no)"

if [ -z "${JWT_SECRET:-}" ]; then
    log "WARNING: JWT_SECRET is empty"
fi

# 9. 启动 Spring Boot
log "starting Spring Boot on port ${PORT:-8080}"

java ${JAVA_OPTS:-} \
    -Dhttp.proxyHost="$TS_PROXY_HOST" \
    -Dhttp.proxyPort="$TS_PROXY_PORT" \
    -Dhttps.proxyHost="$TS_PROXY_HOST" \
    -Dhttps.proxyPort="$TS_PROXY_PORT" \
    -Dserver.port="${PORT:-8080}" \
    -Dspring.profiles.active=prod \
    -jar /app/app.jar "$@" &

APP_PID=$!

log "Spring Boot process started with PID ${APP_PID}"

# 10. 监控两个核心进程
EXIT_CODE=0

while :; do
    if [ "$STOPPING" -eq 1 ]; then
        EXIT_CODE=143
        break
    fi

    if ! kill -0 "$TAILSCALED_PID" 2>/dev/null; then
        log "ERROR: tailscaled exited unexpectedly"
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

log "container main process exiting with code ${EXIT_CODE}"

exit "$EXIT_CODE"
