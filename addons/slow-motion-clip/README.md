# BBS Slow Motion Clip (development)

Target: **BBS FS 2.7 / Minecraft 1.20.1 / Fabric / Java 17**.

This is a separate addon project under development. The first committed milestone is the time-warp curve engine: output timeline ticks map to source-film ticks using editable key points and Linear, Ease In, Ease Out, Ease In-Out, or Step interpolation.

## Intended behaviour

- A camera-clip style Slow Motion section with multiple speed keyframes.
- Speed is expressed as source-time progression per output-time progression (e.g. 0.25x means four output ticks advance one source tick).
- Smooth entry and exit, multiple slow-motion sections, and independent camera-time options.
- The same mapped source time must drive replay actors, camera clips, particles/effects where supported, preview playback, and final frame export. Slowing only `CameraClipContext` is explicitly not considered a complete implementation.

## Build

First publish the matching BBS build to Maven local from the repository root:

```powershell
.\gradlew.bat publishToMavenLocal
```

Then build this addon:

```powershell
cd addons\slow-motion-clip
..\..\gradlew.bat build
```

The resulting jar will be in `addons/slow-motion-clip/build/libs/`.

## Current milestone

- [x] Separate addon Gradle project and Fabric metadata
- [x] BBS API v2 compatibility guard
- [x] Deterministic monotonic time-warp curve with interpolation modes
- [ ] Register a persistent Slow Motion camera clip and its editor panel
- [ ] Connect the curve to the shared film-controller clock (not just the camera)
- [ ] Synchronize preview and video-export frame sampling
- [ ] Add automated tests and verify an in-game render

No release jar is claimed until those integration steps build and are tested in BBS.
