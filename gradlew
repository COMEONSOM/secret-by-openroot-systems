#!/usr/bin/env sh
# Lightweight Gradle bootstrapper for this project.
# Downloads and caches the pinned Gradle 8.13 distribution on first use.
set -eu

APP_HOME="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
GRADLE_VERSION="8.13"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
BOOTSTRAP_DIR="$GRADLE_USER_HOME/openroot-gradle-bootstrap"
DIST_DIR="$BOOTSTRAP_DIR/gradle-$GRADLE_VERSION"
ZIP_FILE="$BOOTSTRAP_DIR/gradle-$GRADLE_VERSION-bin.zip"
EXPECTED_SHA256="20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78"

if [ ! -x "$DIST_DIR/bin/gradle" ]; then
  mkdir -p "$BOOTSTRAP_DIR"
  if [ ! -f "$ZIP_FILE" ]; then
    echo "Downloading Gradle $GRADLE_VERSION (first build only)..."
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP_FILE"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$ZIP_FILE" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    else
      echo "Install curl or wget, or install Gradle $GRADLE_VERSION manually." >&2
      exit 1
    fi
  fi
  if command -v sha256sum >/dev/null 2>&1; then
    ACTUAL="$(sha256sum "$ZIP_FILE" | awk '{print $1}')"
  elif command -v shasum >/dev/null 2>&1; then
    ACTUAL="$(shasum -a 256 "$ZIP_FILE" | awk '{print $1}')"
  else
    echo "A SHA-256 utility is required to verify the Gradle download." >&2
    exit 1
  fi
  if [ "$ACTUAL" != "$EXPECTED_SHA256" ]; then
    rm -f "$ZIP_FILE"
    echo "Gradle download checksum did not match. Please retry." >&2
    exit 1
  fi
  if ! command -v unzip >/dev/null 2>&1; then
    echo "Install unzip to extract Gradle." >&2
    exit 1
  fi
  unzip -q -o "$ZIP_FILE" -d "$BOOTSTRAP_DIR"
fi

exec "$DIST_DIR/bin/gradle" -p "$APP_HOME" "$@"
