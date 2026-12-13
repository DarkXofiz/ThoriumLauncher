#!/usr/bin/env bash
set -euo pipefail
APK="${1:?kullanım: recover.sh dosya.apk}"; OUT=recovered; mkdir -p "$OUT"
command -v jadx >/dev/null || { echo "jadx kurun: https://github.com/skylot/jadx"; exit 1; }
command -v apktool >/dev/null || { echo "apktool kurun: https://apktool.org"; exit 1; }
jadx -d "$OUT/java" --show-bad-code "$APK" || true
apktool d -f -o "$OUT/res" "$APK"
echo "Tamam: $OUT/"
