#!/usr/bin/env bash
# Runs only inside an explicitly enabled CircleCI job.
set -euo pipefail
: "${BASH_ENV:?CircleCI shell environment file is required}"
command -v python3 >/dev/null
command -v openssl >/dev/null
command -v curl >/dev/null
command -v sdkmanager >/dev/null

# Prefer the container's JDK 21 to avoid redundant downloads.
java_major="$(java -XshowSettings:properties -version 2>&1 | awk '/java.specification.version =/ {print $NF; exit}' || true)"
if [[ "$java_major" == "21" ]] && command -v javac >/dev/null; then
  JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
else
  # The fallback is the exact archive verified in the existing toolchain lock.
  jdk_url="$(python3 -c 'import json; print(json.load(open("reference/toolchain-lock.json"))["downloads"][0]["url"])')"
  jdk_sha="$(python3 -c 'import json; print(json.load(open("reference/toolchain-lock.json"))["downloads"][0]["sha256"])')"
  jdk_archive="$(mktemp)"
  trap 'rm -f "$jdk_archive"' EXIT
  curl --fail --show-error --location --retry 2 --max-time 300 "$jdk_url" -o "$jdk_archive"
  printf '%s  %s\n' "$jdk_sha" "$jdk_archive" | sha256sum -c -
  JAVA_HOME="$HOME/.madar-toolchain/jdk21"
  mkdir -p "$JAVA_HOME"
  tar -xzf "$jdk_archive" --strip-components=1 -C "$JAVA_HOME"
fi
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
"$JAVA_HOME/bin/javac" -version
ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
: "${ANDROID_SDK_ROOT:?Android SDK directory is missing}"
export ANDROID_SDK_ROOT ANDROID_HOME="$ANDROID_SDK_ROOT"
if [[ ! -f "$ANDROID_SDK_ROOT/platforms/android-36/android.jar" || ! -x "$ANDROID_SDK_ROOT/build-tools/36.0.0/apksigner" ]]; then
  sdkmanager --sdk_root="$ANDROID_SDK_ROOT" --install "platforms;android-36" "build-tools;36.0.0"
fi
test -f "$ANDROID_SDK_ROOT/platforms/android-36/android.jar"
test -x "$ANDROID_SDK_ROOT/build-tools/36.0.0/apksigner"
test -x "$ANDROID_SDK_ROOT/build-tools/36.0.0/aapt2"
test -x ./gradlew
{
  printf 'export JAVA_HOME=%q\n' "$JAVA_HOME"
  printf 'export ANDROID_SDK_ROOT=%q\n' "$ANDROID_SDK_ROOT"
  printf 'export ANDROID_HOME=%q\n' "$ANDROID_SDK_ROOT"
  printf 'export PATH=%q/bin:$PATH\n' "$JAVA_HOME"
} >> "$BASH_ENV"
