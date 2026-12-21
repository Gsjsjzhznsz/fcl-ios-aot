# Upstream Patches (`FCL-Team/FoldCraftLauncher`)

Keep all modifications to upstream `FoldCraftLauncher` as minimal `.patch` files in this directory so syncing upstream only requires:

```bash
./scripts/sync_upstream.sh
```

## Workflow
1. Run `./scripts/sync_upstream.sh` to clone/reset `upstream/FoldCraftLauncher`.
2. Make minimal edits inside `upstream/FoldCraftLauncher` (only touch `com.tungsten.fclcore` hooks where iOS differs from Android).
3. Run `./scripts/export_patches.sh` to regenerate `patches/0001-fclcore-ios-compat.patch`.
4. Commit only the `.patch` file — never commit `upstream/`.
