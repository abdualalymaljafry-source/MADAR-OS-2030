#!/usr/bin/env sh
set -eu
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
: "${1:?Provide a checkout of the pinned ZXing upstream repository}"
source=$(cd "$1" && pwd)
[ "$(git -C "$source" rev-parse HEAD)" = 438c36208697bc18759c287beab582d2288ebc21 ]
[ -z "$(git -C "$source" status --porcelain)" ]
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT HUP INT TERM
find "$source/core/src/main/java" -name '*.java' > "$classes/sources"
"$JAVA_HOME/bin/javac" --release 17 -d "$classes" @"$classes/sources" core/src/main/java/com/madar/core/Domain.java app/src/main/java/com/madar/os/scanner/OfflineBarcode.java app/src/test/java/com/madar/os/scanner/OfflineBarcodeSmoke.java
"$JAVA_HOME/bin/java" -cp "$classes" com.madar.os.scanner.OfflineBarcodeSmoke
