#!/usr/bin/env bash
set -euo pipefail

docker compose down
mvn -q clean package -DskipTests
docker compose up --build -d
