# Vectors — Forge 1.16.5 port

A Java 8 / Forge 36.2.42 compatibility port workspace for the original Vectors optimization mod.

## Target profile
- Minecraft: **1.16.5**
- Forge: **36.2.42**
- Java: **8**
- Optional graphics compatibility target: **OptiFine HD U G8**
- Legacy graphics target: **OpenGL 2.1-class hardware**

## Status: compatibility scaffold, not a completed port

This repository currently contains the 1.16.5 Forge project skeleton and build pipeline. It does **not** yet contain the original mod's optimization implementation. The original 1.20.1 JAR's source/classes and mixin behavior must be examined before claiming logic parity. Renderer mixins and chunk/terrain internals need a 1.16.5-specific implementation; changing metadata or bytecode targets is not a valid port.

The original archive was identified as Vectors 1.6.9, with Java 8-compatible core classes but Java 17-compiled rendering classes. This scaffold intentionally avoids pretending those Java 17 classes can run on Java 8.

## Build
Install JDK 8 and Gradle 6.8.3, then run:
```sh
gradle --no-daemon build
```
The distributable JAR is produced under `build/libs/`.

## Compatibility notes
- Do not add Java 9+ APIs, records, or newer language features.
- Do not require OpenGL 3.x, Vulkan, compute shaders, or modern GPU extensions.
- OptiFine compatibility must be verified against HD U G8 in an actual client. Avoid overlapping ownership of terrain rendering and shader hooks.
- Performance claims require before/after measurements on the target client.

## License
The original archive reports an MIT license. Before copying or adapting implementation code, preserve the original copyright and license notice in relevant source files and include the complete license text. The scaffold itself is provided under MIT; see [LICENSE](LICENSE).
