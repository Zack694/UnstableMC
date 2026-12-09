# Servux, Litematica & Plugin Compatibility

## Opt-In Servux / Litematica EasyPlace v3 Bridge

UnstableMC includes a built-in, lightweight Servux protocol bridge (`UnstableMCServuxBridge`) supporting:
- `servux:litematics` (Litematica EasyPlace v3 & schematic block/entity sync)
- `servux:structures` (MiniHUD structure bounding boxes)
- `servux:entity_data` (Entity NBT inspection)
- `servux:hud_metadata` (HUD metadata sync)

### Enabling Servux
1. Open `config/unstablemc.yml`.
2. Set `servux.enabled: true`.
3. Run `/unstablemc reload` (no server restart needed).

### Zero ViaVersion Conflict (`strict-native-protocol-only: true`)
When enabled, UnstableMC **never** broadcasts Servux packets to players who have not registered a `servux:*` plugin channel. Additionally, if **ViaVersion** is installed, UnstableMC queries `com.viaversion.viaversion.api.Via` to verify that the player's protocol version matches the native 1.21.11 server protocol before emitting Servux payloads—preventing cross-version disconnects.

## Plugin Compatibility Matrix

UnstableMC's `ServerBuildInfoImpl.isBrandCompatible` returns `true` for both `unstablemc:unstablemc` and `papermc:paper`, keeping full API & NMS compatibility with:

- **ViaVersion / ViaBackwards / ViaRewind**: Full compatibility, protected by strict Servux protocol gating.
- **AuthMeReloaded**: Full compatibility (no login pipeline or packet listener modifications).
- **GrimAC**: Full compatibility (preserves standard Paper/Netty packet ordering and exact player knockback packets).
- **Vulcan**: Full compatibility (exact vanilla player physics and standard Bukkit/Paper event firing).
