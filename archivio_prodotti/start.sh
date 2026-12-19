#!/usr/bin/env bash
set -euo pipefail

# Compila il WAR e avvia Tomcat in background sulla porta host 8081.
mvn -q clean package -DskipTests
docker compose up --build -d
