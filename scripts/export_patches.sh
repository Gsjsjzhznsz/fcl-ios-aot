#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM_DIR="$ROOT_DIR/upstream/FoldCraftLauncher"
PATCH_DIR="$ROOT_DIR/patches"

if [ ! -d "$UPSTREAM_DIR/.git" ]; then
  echo "ERROR: Upstream repo not found. Run scripts/sync_upstream.sh first." >&2
  exit 1
fi

mkdir -p "$PATCH_DIR"
OUT_PATCH="$PATCH_DIR/0001-fclcore-ios-compat.patch"
git -C "$UPSTREAM_DIR" diff > "$OUT_PATCH"

if [ ! -s "$OUT_PATCH" ]; then
  rm -f "$OUT_PATCH"
  echo "No uncommitted changes in upstream/FoldCraftLauncher."
else
  echo "Exported patch to: $OUT_PATCH"
fi
