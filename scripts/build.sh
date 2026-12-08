#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if command -v mvn >/dev/null; then
  mvn clean package
else
  : "${SERVLET_API_JAR:?Укажите путь к javax.servlet-api 4.0 или установите Maven}"
  rm -rf target/war
  mkdir -p target/war/WEB-INF/classes
  cp -R src/main/webapp/. target/war/
  javac --release 11 -encoding UTF-8 -cp "$SERVLET_API_JAR" -d target/war/WEB-INF/classes src/main/java/app/*.java
  jar --create --file target/lab3.war -C target/war .
fi
