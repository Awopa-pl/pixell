# pixel — 3D Voxel Survival

Java 17 + LibGDX first-person voxel survival prototype. The shared game code is in
`core`; the desktop launcher is in `lwjgl3`.

## Windows build from GitHub

Every push to `main`/`master`, pull request, or manual workflow run builds a Windows
installer (`pixel-*.exe`) using GitHub Actions.

1. Create a GitHub repository named `pixel`.
2. Upload/push the contents of this folder to the repository's `main` branch.
3. Open the repository's **Actions** tab and select **Build pixel for Windows**.
4. When the run completes, open it and download **pixel-windows-exe** under Artifacts.
5. To publish a versioned Release, create and push a tag such as `v0.1.0`. The workflow
   will attach the `.exe` installer to the GitHub Release.

## Run locally

Requirements: JDK 17 and Gradle 8.10.2 or newer.

```bash
gradle :lwjgl3:run
```

## Controls

- Mouse: look around
- W / A / S / D: move
- Space: jump
- Left Shift: sprint
- Escape: release/capture mouse

## Notes

This is an early prototype, not a finished survival game. The Windows workflow creates
an installer from the desktop application distribution. Android support, touch controls,
texture atlases, inventory, crafting, saving and multiplayer are future tasks.
