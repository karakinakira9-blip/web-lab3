#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${WILDFLY_HOME:?Укажите каталог WildFly 26.x}"
: "${PORTBASE:?Укажите выданный преподавателем portbase}"
[[ "$PORTBASE" =~ ^[0-9]+$ ]] && (( 10#$PORTBASE >= 1024 && 10#$PORTBASE <= 64500 )) || { echo 'Некорректный PORTBASE'; exit 1; }
base=$((10#$PORTBASE))
./scripts/build.sh
cp target/lab3.war "$WILDFLY_HOME/standalone/deployments/lab3.war"
touch "$WILDFLY_HOME/standalone/deployments/lab3.war.dodeploy"
# PORTBASE используется как HTTP-порт; остальные стандартные порты смещаются тем же offset.
exec "$WILDFLY_HOME/bin/standalone.sh" -c standalone.xml -b 0.0.0.0 -Djboss.socket.binding.port-offset="$((base-8080))"
