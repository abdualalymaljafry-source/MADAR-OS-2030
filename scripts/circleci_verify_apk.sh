#!/usr/bin/env bash
# Never sign releases or upload an APK until all checks pass.
set -euo pipefail
: "${ANDROID_SDK_ROOT:?Android SDK root is required}"
apk="app/build/outputs/apk/debug/app-debug.apk"
tools="$ANDROID_SDK_ROOT/build-tools/36.0.0"
python3 scripts/check_recovery_readiness.py
test -s "$apk"
mkdir -p verified-artifacts
python3 scripts/check_starter_content.py "$apk" | tee verified-artifacts/content-report.json
python3 scripts/check_release_size.py "$apk" | tee verified-artifacts/size-report.json
"$tools/apksigner" verify --verbose --print-certs "$apk" | tee verified-artifacts/signature-report.txt
"$tools/aapt2" dump badging "$apk" | tee verified-artifacts/package-report.txt
grep -F "package: name='com.madar.os' versionCode='4' versionName='0.4.0-recovery'" verified-artifacts/package-report.txt
# AAPT2 36 emits minSdkVersion; older build tools emit sdkVersion.
grep -Ex "(minSdkVersion|sdkVersion):'26'" verified-artifacts/package-report.txt
grep -Fx "targetSdkVersion:'36'" verified-artifacts/package-report.txt
# Only copy the debug artifact after all checks have returned successfully.
cp "$apk" verified-artifacts/MADAR-OS-2030-v0.4-recovery-debug.apk
(cd verified-artifacts && sha256sum MADAR-OS-2030-v0.4-recovery-debug.apk > SHA256SUMS.txt)
