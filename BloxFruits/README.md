# Blox Fruits Adventure — Stage 1

Fabric 1.21.1 / Java 21 / Yarn. Stage 1 includes persistent server-owned player progression, XP/leveling from player-killed mobs, Beli, Energy, CustomPayload networking, a HUD, and a stats screen (press K).

## Build
```bash
gradle clean build
```
On Windows, run the same command in Command Prompt or PowerShell after installing Gradle 8.11.1.

The remapped distributable is written to `build/libs/bloxfruits-0.1.0.jar`.

- Player progression is stored in the server overworld's PersistentState.
- Clients cannot submit XP, Beli, or stat values.
- The server sends a read-only stats snapshot on join, on request, and every second.
- Level cap is 1000. XP requirements and derived scaling are centralized in LevelScalingUtil.
