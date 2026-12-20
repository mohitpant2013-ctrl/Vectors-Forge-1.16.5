# Vectors — Forge 1.16.5

A Java 8 port of the portable Vectors 1.6.9 performance core for Minecraft 1.16.5 / Forge 36.2.42.

## Port status

The repository now contains working Java 8 implementations of the original archive's portable core systems:

- Frame-time statistics (percentiles, spikes, stability and low-percentile FPS)
- Adaptive quality controller with the original hysteresis thresholds and cooldown behavior
- Frame history ring buffer
- Chunk queue pruning and nearest/recompile task selection
- Per-tick particle admission budget
- Configuration model with validated legacy-safe settings
- Forge client render-tick telemetry integration

The original archive's Java 17 terrain renderer, 1.20.1/Fabric mixins, shader/compute paths, and modern GPU buffer systems are **not** copied into this build. They depend on newer Minecraft internals and/or graphics APIs and require separate 1.16.5-specific ports. This implementation therefore does not claim full rendering parity yet.

## Target

- Minecraft 1.16.5
- Forge 36.2.42
- Java 8
- OptiFine HD U G8 compatibility target (not yet runtime-verified)
- OpenGL 2.1-safe design; no Vulkan, compute shader, or GL 3.x requirement

## Build

Use JDK 8 and Gradle 6.8.3:

```sh
gradle --no-daemon build
```

Output: `build/libs/vectors-*.jar`.

## Important

The portable algorithms are implemented, but the Forge integration currently samples frame timings only. Entity, particle and terrain optimizations still need dedicated 1.16.5 event/mixin hooks and in-game profiling before they can be enabled or advertised as active optimizations.

## License

MIT. The upstream archive reports MIT licensing; preserve its notice when distributing adapted implementations.
