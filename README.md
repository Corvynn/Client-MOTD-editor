# MOTD Look (Fabric, Minecraft 1.21.11, client only)

Changes how servers look in your own multiplayer list. Nothing is sent to servers
and servers.dat is never given your custom values.

## Build (Windows)
1. Install JDK 21 (Temurin 21 from adoptium.net).
2. Open PowerShell in this folder and run: .\gradlew.bat build
3. The mod is build\libs\motdlook-1.0.0.jar

The first build downloads Minecraft and can take several minutes.

No JDK: push this folder to a GitHub repo and download the jar from the
Actions tab (workflow "build", artifact "motdlook").

## Install
1. Install Fabric Loader for 1.21.11 (fabricmc.net/use).
2. Put the jar in %APPDATA%\.minecraft\mods
Fabric API is not needed.

## Use
Multiplayer, select a server, "Edit Look" (top right).
Settings are stored in config\motdlook.json. Addresses ignore letter case and
a default :25565. Images are center-cropped to a square, then resized to 64x64.
Reset to Original clears the form; Save makes it permanent.
