#!/usr/bin/env bash
set -euo pipefail

echo "Build backend"
(cd backend && ./mvnw clean package)

echo "Run backend"
(cd backend && java -jar target/appointment-api-0.0.1-SNAPSHOT.jar)
