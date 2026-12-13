#!/usr/bin/env bash
# Only adds missing non-code files. Never edits existing source.
[ -e .gitignore ] || printf 'build/\n.gradle/\nlocal.properties\n*.iml\n.idea/\n*.apk\n*.jar\n' > .gitignore
