#!/usr/bin/env sh
# Independent host checks; caller supplies pinned Maven JARs, no network here.
set -eu
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
: "${1:?Provide directory with pinned Maven JARs and JUnit 4.13.2/Hamcrest 1.3/org.json 20250517}"
jars=$(cd "$1" && pwd)
cd "$(dirname "$0")/.."
python3 - "$jars" <<'PY'
import hashlib,json,pathlib,sys
root=pathlib.Path(sys.argv[1])
for a in json.load(open('reference/v06-advanced-source-lock.json'))['artifacts']:
    p=root/(a['coordinate'].split(':')[1]+'-'+a['version']+'.jar')
    if hashlib.sha256(p.read_bytes()).hexdigest()!=a['sha256']:
        raise SystemExit('Artifact hash mismatch: '+str(p))
PY
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT HUP INT TERM
"$JAVA_HOME/bin/javac" --release 17 -cp "$jars/*" -d "$classes" \
  core/src/main/java/com/madar/core/Domain.java \
  app/src/main/java/com/madar/os/advanced/*.java \
  app/src/test/java/com/madar/os/advanced/AdvancedIntegrationTest.java \
  app/src/androidTest/java/com/madar/os/GrocyStockDeviceTest.java
"$JAVA_HOME/bin/java" -cp "$classes:$jars/*" org.junit.runner.JUnitCore \
  com.madar.os.advanced.AdvancedIntegrationTest com.madar.os.GrocyStockDeviceTest
