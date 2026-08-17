#!/usr/bin/env bash
set -euo pipefail

echo "Build backend"
(cd ../backend && ./mvnw clean package)

echo "Run backend"
(cd ../backend && java -jar target/appointment-api-0.0.1-SNAPSHOT.jar) &

echo "Build frontend"
(cd ../frontend && npm install && npm run build)

echo "Run frontend"
(cd ../frontend && npm run dev) &

echo "Application running..."
