#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/upstream.lock"

UPSTREAM_DIR="$ROOT_DIR/upstream/FoldCraftLauncher"
EXTRACT_DIR="$ROOT_DIR/build/extracted-fclcore/src/main/java"
RES_OUT_DIR="$ROOT_DIR/build/fcl-res"
PATCH_DIR="$ROOT_DIR/patches"

if [ "${SKIP_GIT_SYNC:-0}" != "1" ]; then
  echo "==> [1/5] Syncing upstream FoldCraftLauncher ($UPSTREAM_BRANCH)..."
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
else
  echo "==> [1/5] Skipping git fetch (SKIP_GIT_SYNC=1)"
fi

echo "==> [2/5] Applying patches from $PATCH_DIR..."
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

echo "==> [3/5] Locating full upstream FCL source tree..."
if [ -d "$UPSTREAM_DIR/FCL/src/main/java/com/tungsten/fclcore" ]; then
  JAVA_ROOT="$UPSTREAM_DIR/FCL/src/main/java"
else
  echo "ERROR: Could not locate FCL/src/main/java in upstream repository." >&2
  exit 1
fi
echo "    Found full FCL sources at: $JAVA_ROOT"

echo "==> [4/5] Extracting FULL upstream FCL (fclcore, fcllibrary, fclauncher, fcl, mio, hmcl, ZipFileSystem)..."
rm -rf "$EXTRACT_DIR"
mkdir -p "$EXTRACT_DIR/com/tungsten"
for pkg in fclcore fcllibrary fclauncher fcl; do
  if [ -d "$JAVA_ROOT/com/tungsten/$pkg" ]; then
    cp -R "$JAVA_ROOT/com/tungsten/$pkg" "$EXTRACT_DIR/com/tungsten/$pkg"
  fi
done

for extra in com/mio org/jackhuang/hmcl org/lwjgl/glfw com/oracle/dalvik; do
  if [ -d "$JAVA_ROOT/$extra" ]; then
    mkdir -p "$EXTRACT_DIR/$(dirname "$extra")"
    cp -R "$JAVA_ROOT/$extra" "$EXTRACT_DIR/$extra"
  fi
done

if [ -d "$UPSTREAM_DIR/ZipFileSystem/src/main/java/com/sun/nio/zipfs" ]; then
  mkdir -p "$EXTRACT_DIR/com/sun/nio"
  cp -R "$UPSTREAM_DIR/ZipFileSystem/src/main/java/com/sun/nio/zipfs" "$EXTRACT_DIR/com/sun/nio/zipfs"
fi

if [ -f "$ROOT_DIR/scripts/exclude_android_files.txt" ]; then
  while IFS= read -r relpath; do
    [[ -z "$relpath" || "$relpath" =~ ^# ]] && continue
    target="$EXTRACT_DIR/$relpath"
    if [ -e "$target" ]; then
      echo "    Excluding file: $relpath"
      rm -rf "$target"
    fi
    # Backwards-compat for old fclcore-relative entries
    target_core="$EXTRACT_DIR/com/tungsten/fclcore/$relpath"
    if [ -e "$target_core" ]; then
      echo "    Excluding fclcore file: $relpath"
      rm -rf "$target_core"
    fi
  done < "$ROOT_DIR/scripts/exclude_android_files.txt"
fi

echo "==> [5/5] Extracting ALL upstream FCL Android UI resources & generating R/BuildConfig/ViewBinding..."
rm -rf "$RES_OUT_DIR"
mkdir -p "$RES_OUT_DIR"
UPSTREAM_RES="$UPSTREAM_DIR/FCL/src/main/res"
for sub in layout drawable anim mipmap mipmap-anydpi-v26 mipmap-hdpi mipmap-mdpi mipmap-xhdpi mipmap-xxhdpi mipmap-xxxhdpi raw xml xml-v33 values values-zh values-zh-rCN values-zh-rHK values-zh-rTW values-night values-v31; do
  if [ -d "$UPSTREAM_RES/$sub" ]; then
    cp -R "$UPSTREAM_RES/$sub" "$RES_OUT_DIR/$sub"
  fi
done
echo "    Extracted FCL UI resources to: $RES_OUT_DIR"
ASSETS_OUT_DIR="$ROOT_DIR/build/extracted-fclcore/src/main/resources/assets"
rm -rf "$ASSETS_OUT_DIR"
mkdir -p "$ASSETS_OUT_DIR"
if [ -d "$UPSTREAM_DIR/FCL/src/main/assets" ]; then
  for item in controllers legal img game addon options.txt microsoft_auth.html; do
    if [ -e "$UPSTREAM_DIR/FCL/src/main/assets/$item" ]; then
      cp -R "$UPSTREAM_DIR/FCL/src/main/assets/$item" "$ASSETS_OUT_DIR/$item"
    fi
  done
fi
python3 "$ROOT_DIR/scripts/generate_r_java.py" "$RES_OUT_DIR" "$EXTRACT_DIR"

echo "==> Sync & extraction complete. Upstream HEAD: $(git -C "$UPSTREAM_DIR" rev-parse --short HEAD)"
