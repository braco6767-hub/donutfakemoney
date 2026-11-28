# Donut Local Sim (Fabric 1.21.11)

A **client-side visual simulation** inspired by the small DonutSMP balance display in the supplied screenshot. It draws a separate HUD panel on the right side with a visible `LOCAL SIM` label.

## Commands
- `/fakebalance 10B` — sets the local simulated balance.
- `/fakebal` — prints the local simulated balance.
- `/pay Player 1B` — displays a message prefixed with `[LOCAL SIM]`.

## Important
- This mod does not send money, run a real server payment, change DonutSMP data, or alter anyone's real balance.
- The HUD is a separate local overlay, not the server's scoreboard.
- The project source has not been compiled or runtime-tested in this environment. Minecraft/Fabric API signatures and dependency versions may need updating if Fabric changes them.

## Build
Use Java 21 and Gradle, then run:

```bash
gradle build
```

The jar should be in `build/libs/`.
