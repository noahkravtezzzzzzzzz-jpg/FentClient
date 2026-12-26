# FentClient (Minecraft 26.2, Fabric)

NOT YET COMPILED OR TESTED. Expect that the first build may show errors.

## Features
- White settings menu: press Right Shift, or use the button in the pause menu
- HUD: FPS, coordinates, totem count, armor durability
- Hit particles
- Rounded, chubby sheep or alien look for your own player (only you see it)
- Emote wheel on B: Griddy, Billy Bounce, Dance (only you see them; sneak or take damage to stop)

## Build without installing anything (GitHub)
1. Make a free GitHub account and a new repository.
2. Upload everything in this folder, including the hidden .github folder.
   If .github will not upload, use "Add file > Create new file", name it
   .github/workflows/build.yml and paste in the contents.
3. Open the Actions tab and wait for "build" to finish.
4. Download the FentClient artifact. Use the .jar inside (not one ending -sources).

## Or build on your computer
Install JDK 25, open a terminal in this folder and run
`gradlew.bat build` (Windows) or `./gradlew build` (Mac/Linux).
The jar is in build/libs.

## Install
1. Install Fabric Loader for 26.2 from fabricmc.net.
2. Put the Fabric API jar for 26.2 and the FentClient jar in your mods folder.

## Before joining DonutSMP
Check the current server rules and ask staff whether this mod is allowed.
