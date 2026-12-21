#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/upstream.lock"

UPSTREAM_DIR="$ROOT_DIR/upstream/FoldCraftLauncher"
EXTRACT_DIR="$ROOT_DIR/build/extracted-fclcore/src/main/java"
PATCH_DIR="$ROOT_DIR/patches"

echo "==> [1/4] Syncing upstream FoldCraftLauncher ($UPSTREAM_BRANCH)..."
if [ ! -d "$UPSTREAM_DIR/.git" ]; then
  mkdir -p "$(dirname "$UPSTREAM_DIR")"
  git clone --depth 1 --branch "$UPSTREAM_BRANCH" "$UPSTREAM_REPO" "$UPSTREAM_DIR"
else
  git -C "$UPSTREAM_DIR" fetch origin "$UPSTREAM_BRANCH" --depth 1
  git -C "$UPSTREAM_DIR" reset --hard "origin/$UPSTREAM_BRANCH"
  git -C "$UPSTREAM_DIR" clean -fdx
fi

if [ -n "${UPSTREAM_COMMIT:-}" ]; then
  git -C "$UPSTREAM_DIR" fetch origin "$UPSTREAM_COMMIT" --depth 1
  git -C "$UPSTREAM_DIR" checkout --force "$UPSTREAM_COMMIT"
fi

echo "==> [2/4] Applying patches from $PATCH_DIR..."
shopt -s nullglob
PATCHES=("$PATCH_DIR"/*.patch)
if [ ${#PATCHES[@]} -eq 0 ]; then
  echo "    No .patch files found in $PATCH_DIR (skipping)."
else
  for p in "${PATCHES[@]}"; do
    echo "    Applying $(basename "$p")..."
    git -C "$UPSTREAM_DIR" apply --check "$p"
    git -C "$UPSTREAM_DIR" apply "$p"
  done
fi

echo "==> [3/4] Locating com.tungsten.fclcore source tree..."
if [ -d "$UPSTREAM_DIR/FCL/src/main/java/com/tungsten/fclcore" ]; then
  JAVA_ROOT="$UPSTREAM_DIR/FCL/src/main/java"
elif [ -d "$UPSTREAM_DIR/FCLCore/src/main/java/com/tungsten/fclcore" ]; then
  JAVA_ROOT="$UPSTREAM_DIR/FCLCore/src/main/java"
else
  echo "ERROR: Could not locate com/tungsten/fclcore in upstream repository." >&2
  exit 1
fi
echo "    Found core sources at: $JAVA_ROOT/com/tungsten/fclcore"

echo "==> [4/4] Extracting pure-Java/Kotlin fclcore + hmcl util + ZipFileSystem..."
rm -rf "$EXTRACT_DIR"
mkdir -p "$EXTRACT_DIR/com/tungsten"
cp -R "$JAVA_ROOT/com/tungsten/fclcore" "$EXTRACT_DIR/com/tungsten/fclcore"

if [ -d "$JAVA_ROOT/org/jackhuang/hmcl" ]; then
  mkdir -p "$EXTRACT_DIR/org/jackhuang"
  cp -R "$JAVA_ROOT/org/jackhuang/hmcl" "$EXTRACT_DIR/org/jackhuang/hmcl"
fi

if [ -d "$UPSTREAM_DIR/ZipFileSystem/src/main/java/com/sun/nio/zipfs" ]; then
  mkdir -p "$EXTRACT_DIR/com/sun/nio"
  cp -R "$UPSTREAM_DIR/ZipFileSystem/src/main/java/com/sun/nio/zipfs" "$EXTRACT_DIR/com/sun/nio/zipfs"
fi

if [ -f "$ROOT_DIR/scripts/exclude_android_files.txt" ]; then
  while IFS= read -r relpath; do
    [[ -z "$relpath" || "$relpath" =~ ^# ]] && continue
    target="$EXTRACT_DIR/com/tungsten/fclcore/$relpath"
    if [ -e "$target" ]; then
      echo "    Excluding Android-coupled file: $relpath"
      rm -rf "$target"
    fi
  done < "$ROOT_DIR/scripts/exclude_android_files.txt"
fi

echo "==> Sync & extraction complete. Upstream HEAD: $(git -C "$UPSTREAM_DIR" rev-parse --short HEAD)"
