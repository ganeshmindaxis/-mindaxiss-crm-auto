#!/bin/sh
set -e

echo "=== Starting MindAxiss WhatsApp Web Gateway (port 3001) ==="
cd /app/whatsapp-gateway && PORT=3001 node server.js &

echo "=== Starting MindAxiss Spring Boot Backend (port ${PORT:-8080}) ==="
cd /app
exec java -Djava.security.egd=file:/dev/./urandom -jar app.jar
