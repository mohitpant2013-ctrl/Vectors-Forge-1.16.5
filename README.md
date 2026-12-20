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

The original Java 17 terrain renderer is not copied byte-for-byte: its 1.20.1/Fabric mixins and GPU batching path depend on newer Minecraft internals and modern graphics APIs. A separate Java 8 legacy terrain path is being ported for 1.16.5: it pre-filters the vanilla visible-section list per render layer and keeps the draw calls on Minecraft's existing renderer. The OpenGL 2.1 path does not require compute shaders, SSBOs, indirect draws, or Vulkan.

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

The portable algorithms are implemented, but the Forge integration currently samples frame timings only. Particle/entity hooks and full in-game profiling remain separate work. The terrain layer filter is an early CPU-side renderer optimization and must be runtime-tested with Forge 36.2.42 and OptiFine G8 before performance claims.

## License

MIT. The upstream archive reports MIT licensing; preserve its notice when distributing adapted implementations.
