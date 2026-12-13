#!/usr/bin/env python3
"""Depo denetimi ve Gradle log analizi. Kullanım: bot_check.py repo | bot_check.py log <dosya>"""
import os, re, sys

REQUIRED = ["README.md", "LICENSE", "NOTICE.md", ".gitignore", "gradlew", "settings.gradle.kts", "build.gradle.kts"]
PATTERNS = [
    (r"Could not resolve ([\w\.\-:]+)", "Bağımlılık çözülemedi: repositories (google/mavenCentral/jitpack) ve sürümü kontrol edin."),
    (r"Unsupported class file major version", "JDK uyumsuz: workflow'daki java-version değerini Gradle/AGP sürümüne göre ayarlayın."),
    (r"SDK location not found", "Android SDK bulunamadı: ANDROID_HOME / sdk.dir ayarlayın."),
    (r"Unresolved reference: (\w+)", "Kotlin: tanımsız referans; eksik import/sınıf olabilir."),
    (r"cannot find symbol", "Java: eksik sınıf/import."),
    (r"Execution failed for task ':(\S+)'", "Başarısız görev; ilgili görev çıktısını inceleyin."),
    (r"OutOfMemoryError", "gradle.properties: org.gradle.jvmargs=-Xmx4g ekleyin."),
    (r"Duplicate class", "Çift bağımlılık: exclude veya sürüm hizalaması gerekir."),
]

def repo():
    miss = [f for f in REQUIRED if not os.path.exists(f)]
    lines = ["## Depo denetimi"] + ([f"- ❌ Eksik: `{m}`" for m in miss] or ["- ✅ Gerekli dosyalar tamam"])
    return "\n".join(lines), bool(miss)

def log(path):
    txt = open(path, errors="ignore").read()
    out, seen = ["## Derleme hata analizi"], set()
    for pat, tip in PATTERNS:
        for m in re.finditer(pat, txt):
            key = (pat, m.group(0))
            if key not in seen:
                seen.add(key); out.append(f"- `{m.group(0)[:120]}` → {tip}")
    if len(out) == 1: out.append("- Bilinen bir kalıp bulunamadı; ham logu inceleyin.")
    return "\n".join(out), True

if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "repo"
    report, bad = log(sys.argv[2]) if mode == "log" else repo()
    open("bot-report.md", "a").write(report + "\n\n"); print(report)
    sys.exit(0)  # rapor üretir; karar workflow'dadır
