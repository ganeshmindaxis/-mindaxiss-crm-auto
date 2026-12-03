#!/bin/sh
set -e

(
  cd /app/whatsapp-gateway
  while true; do
    echo "=== Starting MindAxiss WhatsApp Web Gateway (internal 127.0.0.1:3001) ==="
    GATEWAY_PORT=3001 node server.js || true
    echo "=== WhatsApp Gateway exited; restarting in 3s... ==="
    sleep 3
  done
) &

echo "=== Starting MindAxiss Spring Boot Backend (port ${PORT:-8080}) ==="
cd /app
exec java -Djava.security.egd=file:/dev/./urandom -jar app.jar
