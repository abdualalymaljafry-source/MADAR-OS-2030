#!/usr/bin/env sh
set -eu
# No APK task is invoked by default. Use a previously checksum-verified Gradle 9.7.1.
: "${GRADLE_HOME:?Set GRADLE_HOME to verified Gradle 9.7.1}"
: "${JAVA_HOME:?Set JAVA_HOME to verified JDK 21}"
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT to Android SDK}"
cd "$(dirname "$0")/.."
if [ "$#" -eq 0 ]; then set -- :app:compileDebugKotlin; fi
exec "$GRADLE_HOME/bin/gradle" --no-daemon "$@"
