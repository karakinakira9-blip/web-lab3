#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p target/test-classes
javac --release 11 -encoding UTF-8 -d target/test-classes src/main/java/app/{AreaChecker,InputValidator}.java src/test/java/app/AreaCheckerTest.java
java -cp target/test-classes app.AreaCheckerTest
if command -v node >/dev/null; then node --check src/main/webapp/script.js; fi
