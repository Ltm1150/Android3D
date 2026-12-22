# GameHub Windows Runtime

GameHub's Windows-game runtime is based on the open-source Winlator project and its upstream components. This is intentional: a working Windows compatibility stack on Android needs much more than a native ARM64 APK. It needs a Linux userspace, Box64, Wine, graphics translation, audio and input integration.

## Build

The workflow `.github/workflows/gamehub-runtime.yml` checks out the upstream Winlator repository with its required submodules, changes the launcher label to GameHub, builds the ARM64 debug APK, and uploads it as a GitHub Actions artifact.

## Attribution and licenses

- Winlator Android application: LGPL-2.1 (upstream source and license are preserved in the build checkout).
- Box64 / Box86: upstream project by ptitSeb.
- Wine, DXVK, VKD3D, Mesa, PRoot and other bundled components retain their own licenses and notices.

GameHub does not include Windows game files. Users must provide games they are legally entitled to use. Compatibility and performance vary by game and device. This project does not claim that every PC game, or GTA VI, will run.
