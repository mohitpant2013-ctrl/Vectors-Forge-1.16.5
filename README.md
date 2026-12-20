# Vectors — Forge 1.16.5

A Java 8 compatibility port of the portable Vectors 1.6.9 systems for Minecraft 1.16.5 / Forge 36.2.42.

## Legacy implementation in this branch

- Frame-time sampling and percentile statistics (average, p50, p95, p99, p99.9, 1% and 0.1% lows).
- Timed benchmark capture with a five-second warm-up and JSON report output under `config/vectors/benchmarks` (press **P**).
- Bounded frame history, adaptive-quality controller, benchmark sampler and immutable benchmark reports.
- JSON configuration persistence with atomic saves, validation, profile presets and legacy-file migration.
- Client HUD telemetry and a compact in-game settings screen (press **O**).
- Conservative distance culling for living entities and block-entity renderers.
- Per-client-tick particle admission budget with camera-distance filtering and adaptive budget scaling, plus a weather-render toggle.
- Forge chunk-dispatcher task selection using the portable nearest-first selector, cancellation pruning and a bounded rebuild-task quota (can be disabled in settings).
- CPU-side per-render-layer prefilter for visible chunk sections. Vanilla RenderType and VertexBuffer submission remains responsible for actual drawing.

## Graphics compatibility boundary

The legacy path is designed not to require OpenGL 3.x/4.x, Vulkan, compute shaders, SSBOs, indirect draws or persistent mapped buffers. It keeps the existing 1.16.5 renderer and does not attempt to run the original 1.20.1 GPU batcher on an OpenGL 2.1 device.

This is **not byte-for-byte feature parity** with the 1.20.1 Fabric build. Fabric-specific adapters, modern shader paths, NVIDIA-specific submission, sprite-cache integration and the original GPU terrain batcher are not included in this legacy build. The portable chunk queue selector exists as a core utility, but is not yet connected to Forge's chunk dispatcher.

## Target

- Minecraft 1.16.5
- Forge 36.2.42
- Java 8
- OptiFine HD U G8 compatibility target (not runtime-verified)
- OpenGL 2.1-safe rendering design (in-game compatibility and performance still require testing)

## Build

Use JDK 8 and Gradle 7.3.3:

```sh
gradle --no-daemon build
```

Output: `build/libs/vectors-*.jar`. GitHub Actions builds the project and uploads the JAR as an artifact when the build succeeds.

## Test status

A successful compile is necessary but not sufficient. The mixin targets, OptiFine G8 interaction, world-load stability, and frame-time impact must still be checked in an actual 1.16.5 client before treating this port as release-ready. No FPS gain is claimed without repeatable before/after measurements.

## License

MIT. Preserve the upstream MIT notice when distributing adapted implementations.
