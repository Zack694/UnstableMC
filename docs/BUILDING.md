# Building UnstableMC

## Option 1: GitHub Actions (Recommended — Free 16 GB Runners)

Every push to `main` or `ver/1.21.11` (or manual click on **Actions -> Build UnstableMC 1.21.11 Paperclip JAR -> Run workflow**) automatically:
1. Checks out the repository with full git history (`fetch-depth: 0`).
2. Applies all Paper + UnstableMC patches (`./gradlew applyPatches`).
3. Compiles the runnable Mojmap Paperclip JAR (`./gradlew createMojmapPaperclipJar`).
4. Publishes `UnstableMC-1.21.11-Paperclip` as a downloadable build artifact along with `SHA256SUMS.txt`.

## Option 2: Local Build

### Requirements
- **Java 21 LTS (Temurin recommended)**
- **Git**
- **At least 6–8 GB RAM** (Paperweight requires enough memory for Minecraft decompilation/remapping via Vineflower/Codebook + `javac`)

### Build Steps
```bash
git clone https://github.com/Zack694/UnstableMC.git
cd UnstableMC
./scripts/build-unstablemc.sh
```

The runnable JAR will be copied to `./unstablemc-1.21.11-paperclip.jar` along with its SHA-256 checksum.
