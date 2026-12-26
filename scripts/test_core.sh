#!/usr/bin/env sh
set -eu
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT HUP INT TERM
"$JAVA_HOME/bin/javac" --release 17 -d "$classes" core/src/main/java/com/madar/core/*.java core/src/test/java/com/madar/core/*.java
"$JAVA_HOME/bin/java" -cp "$classes" com.madar.core.CoreSmoke
"$JAVA_HOME/bin/java" -cp "$classes" com.madar.core.StarterCatalogSmoke
"$JAVA_HOME/bin/java" -cp "$classes" com.madar.core.SectionToolsSmoke
"$JAVA_HOME/bin/java" -cp "$classes" com.madar.core.SectionToolsInventory > "$classes/runtime-inventory.json"
python3 scripts/check_starter_content.py --runtime-report "$classes/runtime-inventory.json"
python3 scripts/expand_starter_content.py
python3 -m unittest discover -s tests -v
