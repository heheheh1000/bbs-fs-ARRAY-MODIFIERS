# BBS Slow Motion Clip

Target: **BBS FS 2.7 / Minecraft 1.20.1 / Fabric / Java 17**.

## Implemented

- Separate Fabric addon with common and client BBS addon entrypoints.
- Registers `bbsslowmotion:slow_motion` as a clip on the BBS camera timeline.
- Dedicated in-BBS speed keyframe editor using BBS's built-in double keyframe system.
- Speed values: 1.0 = normal, 0.5 = half speed, 0.25 = quarter speed; 0 = freeze.
- Multiple slow-motion sections are supported. The highest-layer enabled section wins if sections overlap.
- Shared output-time to source-time mapping is applied to the `WorldFilmController` replay clock and camera timeline.
- Fractional actor and camera render transitions are scaled by the active speed, so slow motion does not merely skip every few whole ticks.
- The same controller path is used by normal world-film playback and the world video-export controller.

## Important limits

This build is **CI-compiled**, but it has not yet been launched inside a real Minecraft client or verified with a rendered test video. Runtime testing is still required.

The remapper controls BBS film playback: replay actors, their keyframed poses/actions, and the BBS camera clip timeline. It does not slow the entire Minecraft world simulation or guarantee that every external mod's particle/effect system is time-scaled. Camera-independent bullet-time controls are a later feature.

## Build

The repository workflow publishes the matching BBS build to Maven local, then builds this addon with Java 21 as the Gradle/Loom runtime. The addon bytecode targets Java 17. CI runs are serialized and Gradle dependencies are cached to avoid duplicate concurrent downloads.

For a local build from the BBS repository root:

```powershell
.\gradlew.bat publishToMavenLocal
cd addons\slow-motion-clip
..\..\gradlew.bat build
```

Jar output: `addons/slow-motion-clip/build/libs/bbs-slow-motion-clip-0.1.0.jar`.

## Remaining validation

- [ ] Launch Minecraft 1.20.1 with BBS FS 2.7 and this addon.
- [ ] Add a Slow Motion clip to a film camera timeline and edit speed keyframes.
- [ ] Verify actor pose, camera, actions and audio remain synchronized in preview.
- [ ] Export a test video and inspect frame pacing and clip duration.
- [ ] Test save/reload and overlapping sections.
- [ ] Add optional camera-independent bullet-time mode.
