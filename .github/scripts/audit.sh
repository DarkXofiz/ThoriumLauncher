#!/usr/bin/env bash
echo "## Bot audit report"
for f in README.md LICENSE .gitignore gradlew settings.gradle gradle/wrapper/gradle-wrapper.properties; do
  [ -e "$f" ] && echo "- OK: $f" || echo "- MISSING: $f"
done
echo; echo "### TODO/FIXME count"
grep -rIn --exclude-dir=.git --exclude-dir=build -E 'TODO|FIXME' . | wc -l
