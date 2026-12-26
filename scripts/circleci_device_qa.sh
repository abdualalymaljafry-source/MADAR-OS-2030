#!/usr/bin/env bash
# CI only. The isolated emulator is never exposed or used for production signing.
set -euo pipefail
: "${ANDROID_SDK_ROOT:?SDK is required}"
image='system-images;android-30;default;x86_64'
avd=madar_ci_api30
sdkmanager --sdk_root="$ANDROID_SDK_ROOT" --install "$image" "emulator" "platform-tools"
echo no | avdmanager create avd --force --name "$avd" --package "$image"
emulator="$ANDROID_SDK_ROOT/emulator/emulator"
adb="$ANDROID_SDK_ROOT/platform-tools/adb"
"$emulator" -avd "$avd" -no-window -no-audio -no-snapshot -no-boot-anim -gpu swiftshader_indirect > /tmp/madar-emulator.log 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true; tail -n 80 /tmp/madar-emulator.log || true' EXIT
export ANDROID_SERIAL=emulator-5554
timeout 180 "$adb" -s "$ANDROID_SERIAL" wait-for-device
for attempt in $(seq 1 90); do
  if [[ "$("$adb" -s "$ANDROID_SERIAL" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]]; then
    break
  fi
  kill -0 "$pid"
  sleep 2
done
test "$("$adb" -s "$ANDROID_SERIAL" shell getprop sys.boot_completed | tr -d '\r')" = 1
"$adb" -s "$ANDROID_SERIAL" shell settings put global window_animation_scale 0
"$adb" -s "$ANDROID_SERIAL" shell settings put global transition_animation_scale 0
"$adb" -s "$ANDROID_SERIAL" shell settings put global animator_duration_scale 0
"$adb" -s "$ANDROID_SERIAL" shell input keyevent 82
# Tests must not rely on Internet connectivity from the emulator.
"$adb" -s "$ANDROID_SERIAL" shell svc wifi disable
"$adb" -s "$ANDROID_SERIAL" shell svc data disable
./gradlew --no-daemon :app:connectedDebugAndroidTest
