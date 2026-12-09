# Contributing to UnstableMC

Thank you for contributing to **UnstableMC**!

## Core Rules
1. **Zero Vanilla Parity Regression**: Any optimization PR must preserve 100% Vanilla 1.21.11 entity physics, redstone update order, TNT impulse math, and chunk-unloading behavior.
2. **Plugin Compatibility**: Never break Paper API (`io.papermc.paper.*`), Bukkit API (`org.bukkit.*`), or compatibility with ViaVersion, AuthMeReloaded, GrimAC, and Vulcan.
3. **Config Defaults**: Vanilla-parity fixes and safe optimizations default to `true` in `config/unstablemc.yml`; optional client protocol bridges like Servux default to `false`.

## Building Locally
See [docs/BUILDING.md](docs/BUILDING.md) for Java 21 + Gradle build instructions.
