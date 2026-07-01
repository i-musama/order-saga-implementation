#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21 2>/dev/null || /usr/libexec/java_home 2>/dev/null)}"
MVN="${MVN:-$(command -v mvn || echo "$HOME/.m2/wrapper/dists/apache-maven-3.9.16-bin/5grr65jo27hi51sujmtcldfovl/apache-maven-3.9.16/bin/mvn")}"
export PATH="$JAVA_HOME/bin:$(dirname "$MVN"):$PATH"

echo "Starting infrastructure..."
docker compose down -v >/dev/null 2>&1 || true
docker compose up -d

echo "Building project..."
mvn -DskipTests install

echo "Starting services..."
mvn -f warehouse-service spring-boot:run &
mvn -f payments-service spring-boot:run &
sleep 15
mvn -f commerce-api spring-boot:run
