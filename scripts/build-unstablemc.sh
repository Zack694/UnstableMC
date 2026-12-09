#!/usr/bin/env bash
set -euo pipefail

# Builds the runnable UnstableMC 1.21.11 Mojmap Paperclip JAR locally.
# Requires: JDK 21+ and at least 6 GB RAM (for Paperweight Vineflower/Codebook + javac).

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java 21+ is required." >&2
  exit 1
fi

git config user.name >/dev/null 2>&1 || git config --global user.name "UnstableMC Builder"
git config user.email >/dev/null 2>&1 || git config --global user.email "builder@unstablemc.local"

echo "[1/2] Applying Paper + UnstableMC patches..."
./gradlew applyPatches --stacktrace

echo "[2/2] Building runnable UnstableMC Mojmap Paperclip JAR..."
./gradlew createMojmapPaperclipJar --stacktrace

OUT_JAR=$(find paper-server/build/libs -maxdepth 1 -name '*paperclip*.jar' | head -n 1)
if [[ -n "$OUT_JAR" ]]; then
  cp "$OUT_JAR" "$ROOT_DIR/unstablemc-1.21.11-paperclip.jar"
  echo "SUCCESS: Built $ROOT_DIR/unstablemc-1.21.11-paperclip.jar"
  sha256sum "$ROOT_DIR/unstablemc-1.21.11-paperclip.jar"
fi
