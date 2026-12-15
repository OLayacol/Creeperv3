# CREEPER CLIENT — Reference UI build

A client-side Fabric mod project for **Minecraft Java 26.3**. Press **U** in-game
to open the Creeper Client menu.

This revision uses the image supplied by the project owner as the menu's
full-screen visual reference. It preserves the exact green 3D CREEPER CLIENT
wordmark and the two Creeper characters from that image. The menu cards are
drawn by the mod so tabs, scrolling, and enabled/disabled states can respond
to clicks.

## Toolchain

- Minecraft Java 26.3
- Fabric Loader 0.19.5
- Fabric API 0.169.4+26.3
- Fabric Loom 1.17
- Java 25
- GitHub Actions with Gradle 9.6.0

## Compile on GitHub

1. Download and extract this ZIP.
2. Open your repository on GitHub.
3. Use **Add file → Upload files** and upload the extracted project contents.
   Make sure the hidden `.github` folder is included. If GitHub's web uploader
   hides it, upload `.github/workflows/build.yml` separately using
   **Add file → Create new file**.
4. Commit the changes.
5. Open **Actions → Build Creeper Client → Run workflow**.
6. When the run succeeds, open it and download the
   `Creeper-Client-Minecraft-26.3` artifact.

The build produces the remapped mod JAR in `build/libs/`. Choose the main
`creeper-client-0.2.0.jar`, not the `-sources.jar` or `-dev.jar` variants.

## Install

1. Install Fabric Loader for Minecraft 26.3.
2. Install Fabric API 0.169.4+26.3.
3. Put the main Creeper Client JAR in `%appdata%\\.minecraft\\mods`.
4. Launch the Fabric 26.3 profile and press **U**.

## Current functionality

- U opens the menu; Escape or the X closes it.
- The ALL, NEW, HUD, SERVER and MECHANIC tabs filter the visible module cards.
- Scroll over the card area to browse additional modules.
- Clicking a module's enabled/disabled strip changes its state in the menu.
- Clicking OPTIONS opens a small module-options panel.
- The menu is client-side and does not require server installation.

## Development scope

This delivery focuses on matching the supplied menu artwork and making the
menu controls interactive. The module switches currently represent menu
states; they do not yet implement every gameplay feature listed in the
roadmap. HUD overlays, zoom behavior, Freelook, replay recording, cosmetics,
friends/chat, and launcher functions need separate implementation work.

## Notes

This is an independent project and is not affiliated with Mojang, Microsoft,
Lunar Client, or any other Minecraft client.
