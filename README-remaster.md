# SERGE / The Last Signal
A native Windows point-and-click adventure based on the original Serge Java Swing repository.
## Play
Launch `dist/Serge/Serge.exe`. Keep the entire Serge directory; it contains the Java runtime and app/textures. No separate Java installation is required.
Left-click objects and doors; the robot approaches before interacting. Click an inventory item and then an object, or click two compatible inventory items to combine them. Right-click cancels selection. H displays a hint; Esc opens the menu. Progress is saved automatically.
## Assets
`textures/` holds 5 backgrounds (1280x720) and 9 transparent sprite PNGs (160x160). The same files are in `dist/Serge/app/textures/` and `dist/Serge-textures.zip`. Replacing them does not require recompilation. Generated using original Java2D drawing code in TexturePack.java.
## Build
Use a JDK 21 under tools/jdk/<jdk folder>, then run powershell -ExecutionPolicy Bypass -File build-remaster.ps1.
The build compiles all legacy and new Java sources, generates textures, checks game logic and a full click-handler route, renders previews, and packages an executable app image. To preserve custom art, skip the --art command in the build script.
## Scope
Playable first chapter: five rooms, two mechanical puzzles, inventory crafting and a complete ending. The original source is retained except for the entry point and added movement method. The chapter uses a new Swing panel and quest-state class; legacy scenes/minigames are not part of this chapter. Artwork is procedural and stylized, not hand-painted production art.
