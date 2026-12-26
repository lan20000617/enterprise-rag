# syntax=docker/dockerfile:1

# 前端构建阶段
FROM node:22-alpine AS frontend-build

WORKDIR /frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend ./
RUN npm run build

# 后端构建阶段
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
COPY --from=frontend-build /frontend/dist ./src/main/resources/static
RUN mvn -B -q clean package -DskipTests

# 获取官方 Tailscale 静态二进制（固定版本并校验 SHA-256）
FROM alpine:3.22 AS tailscale-bin

ARG TAILSCALE_VERSION=1.106.6
ARG TARGETARCH

RUN set -eux; \
    TS_ARCH="${TARGETARCH:-amd64}"; \
    case "${TS_ARCH}" in \
        amd64) TS_SHA256="c5913f5e0ffe507759df6bdc318c6668b808dd798dd48ccdb085403c3b702eb7" ;; \
        arm64) TS_SHA256="76acc25127c51ea02241030e996e986144d8b9e1097140bba84bd37853ed0c28" ;; \
        *) echo "Unsupported TARGETARCH: ${TS_ARCH}" >&2; exit 1 ;; \
    esac; \
    apk add --no-cache ca-certificates wget; \
    TS_TGZ="tailscale_${TAILSCALE_VERSION}_${TS_ARCH}.tgz"; \
    wget -q -O "/tmp/${TS_TGZ}" "https://pkgs.tailscale.com/stable/${TS_TGZ}"; \
    echo "${TS_SHA256}  /tmp/${TS_TGZ}" | sha256sum -c -; \
    mkdir -p /tmp/ts /out; \
    tar -xzf "/tmp/${TS_TGZ}" -C /tmp/ts; \
    cp "/tmp/ts/tailscale_${TAILSCALE_VERSION}_${TS_ARCH}/tailscale" /out/tailscale; \
    cp "/tmp/ts/tailscale_${TAILSCALE_VERSION}_${TS_ARCH}/tailscaled" /out/tailscaled; \
    chmod 0755 /out/tailscale /out/tailscaled; \
    rm -rf /tmp/ts "/tmp/${TS_TGZ}"

# 第二阶段：运行
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

RUN apk add --no-cache ca-certificates \
    && addgroup -S app \
    && adduser -S app -G app

COPY --from=tailscale-bin /out/tailscale /usr/local/bin/tailscale
COPY --from=tailscale-bin /out/tailscaled /usr/local/bin/tailscaled
COPY --from=build /workspace/target/*.jar /app/app.jar
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh

RUN chmod 0755 /usr/local/bin/docker-entrypoint.sh \
    && mkdir -p /app/uploads/knowledge-documents \
    && chown -R app:app /app

ENV PORT=8080 \
    UPLOAD_DIR=/app/uploads/knowledge-documents \
    GOMEMLIMIT=64MiB \
    JAVA_OPTS="-XX:MaxRAMPercentage=40.0 -XX:InitialRAMPercentage=15.0 -XX:MaxMetaspaceSize=96m -XX:ReservedCodeCacheSize=48m -Xss512k -XX:+UseSerialGC -XX:MaxDirectMemorySize=32m -XX:+ExitOnOutOfMemoryError" \
    TS_STATE_DIR=/tmp/tailscale \
    TS_HOSTNAME=enterprise-rag \
    TS_PROXY_HOST=127.0.0.1 \
    TS_PROXY_PORT=1055

EXPOSE 8080

USER app

ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
