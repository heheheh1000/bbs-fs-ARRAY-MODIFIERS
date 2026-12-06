# BBS Slow Motion Clip

Target: **BBS FS 2.7 / Minecraft 1.20.1 / Fabric / Java 17**.

## Current implementation

- Separate Fabric addon with common and client BBS addon entrypoints.
- Registers `bbsslowmotion:slow_motion` in the camera clip factory.
- Adds a dedicated in-BBS keyframe editor panel for the speed channel.
- Speed keyframes are source-film ticks per output tick: 1.0 = normal, 0.25 = quarter speed.
- The speed curve is integrated and used to sample the underlying camera clip stack.
- Speed keyframes use BBS's built-in double keyframe factory and interpolation controls.

## Important limitation

This first integration remaps the **underlying camera clip stack only**. It does not yet slow replay actors, replay actions, particles or all world simulation. A later controller-level integration must drive all film consumers from a shared remapped clock and must be tested during video export. No full-scene slow-motion claim is made yet.

## Build

From the BBS source checkout, publish BBS to Maven local:

```powershell
.\gradlew.bat publishToMavenLocal
```

Then build the addon:

```powershell
cd addons\slow-motion-clip
..\..\gradlew.bat build
```

Jar output: `addons/slow-motion-clip/build/libs/`.

## CI build

GitHub Actions compiles the matching BBS source into Maven local and then builds the addon jar. The wrapper is invoked through Bash so checkout file-mode differences on Linux do not block the build.

## Remaining work

- [ ] Controller-level shared time remapping for actors and replay actions.
- [ ] Particle/effect time support where underlying systems allow it.
- [ ] Camera-independent / bullet-time mode.
- [ ] Frame-accurate video-export sampling.
- [ ] Compile against the exact BBS 2.7-1.20.1 build and run an in-game test.
