# MOTD Look

A client-side Fabric mod for *Minecraft 1.21.11 that changes how servers look in your multiplayer list. Only you see the changes.

## Features

- **Edit Look** button on the multiplayer screen for the selected server
- Per-server on/off toggle
- Custom two-line MOTD with `&` color and formatting codes
- Custom icon from any PNG or JPG, center-cropped and resized to 64x64
- Live preview, plus Save, Cancel and Reset to Original
- Set only an icon or only a MOTD and the other stays real
- Pings, player count and latency work as normal
- Custom values are never written to `servers.dat`

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put the mod `.jar` in `%APPDATA%\.minecraft\mods`.

Fabric API is not required.

## Usage

1. Open **Multiplayer** and select a server.
2. Click **Edit Look** in the top right.
3. Set your MOTD and/or icon, then press **Save**.

| Code | Effect |
| --- | --- |
| `&0`–`&9`, `&a`–`&f` | Color |
| `&l` | Bold |
| `&o` | Italic |
| `&n` | Underline |
| `&m` | Strikethrough |
| `&k` | Obfuscated |
| `&r` | Reset |

Example: `&a&lMy Server &r&7- home sweet home`

**Reset to Original** clears the form. Press **Save** to make it permanent.

## Configuration

Settings are saved in `config/motdlook.json`. Servers are matched by address, ignoring letter case and the default port `:25565`.
