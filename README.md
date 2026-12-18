# Legacy Network Engine

Made by testmaster7 · [Discord](https://discord.gg/1989xcpvp) · [Latest release](https://github.com/testmaster7/Legacy-Network-Engine/releases/tag/v2026.12.17)

## Fabric downloads

Choose one JAR for your exact Minecraft version. Remove any older copy from your mods folder. Install the matching [Fabric API](https://modrinth.com/mod/fabric-api). Use Java 21 for 1.21.x or Java 25 for 26.x.

[Mod Menu](https://modrinth.com/mod/modmenu) is optional. Open **Mods → Legacy Network Engine → Configure** to change settings. The interface follows Minecraft’s language setting for Spanish, French, German and Japanese, with English as the fallback.

| Minecraft | Download |
| --- | --- |
| 26.4 | [Download 26.4](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.4.jar) |
| 26.3 | [Download 26.3](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.3.jar) |
| 26.2 | [Download 26.2](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.2.jar) |
| 26.1.2 | [Download 26.1.2](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.1.2.jar) |
| 26.1.1 | [Download 26.1.1](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.1.1.jar) |
| 26.1 | [Download 26.1](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B26.1.jar) |
| 1.21.11 | [Download 1.21.11](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.11.jar) |
| 1.21.10 | [Download 1.21.10](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.10.jar) |
| 1.21.9 | [Download 1.21.9](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.9.jar) |
| 1.21.8 | [Download 1.21.8](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.8.jar) |
| 1.21.7 | [Download 1.21.7](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.7.jar) |
| 1.21.6 | [Download 1.21.6](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.6.jar) |
| 1.21.5 | [Download 1.21.5](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.5.jar) |
| 1.21.4 | [Download 1.21.4](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.4.jar) |
| 1.21.3 | [Download 1.21.3](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.3.jar) |
| 1.21.2 | [Download 1.21.2](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.2.jar) |
| 1.21.1 | [Download 1.21.1](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.1.jar) |
| 1.21 | [Download 1.21](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v2026.12.17/legacy-network-engine-1.0.2%2B1.21.jar) |

Compare the server-list ping of your saved addresses for NAC, NAE, NAW or Miami. The panel offers a **Join** button for the quickest successful response in the selected region. You decide whether to connect. NAC is selected by default.

## Compare addresses before joining

1. Open **Multiplayer**. Add the official addresses you want to compare, using only servers you trust. Edit the **Server Name** field to start with a region tag. Leave the **Server Address** unchanged.
2. For example, name two alternative entrances to the same network `[NAC] Dallas` and `[NAC] Central`. Other supported prefixes are `[NAE]`, `[NAW]` and `[Miami]`. Tags are case insensitive. Only tag addresses you're happy to compare together.
3. Scroll through the list so the entries become visible and wait for their ping bars to finish loading. Press **Shift + I**. Choose a region, review the server name and milliseconds, then click **Join**. Failed or unmeasured entries are skipped. Refresh the multiplayer list and reopen the panel to compare again.

## Controls

| Key | Action |
| --- | --- |
| **I** | Toggle regional recommendations. On the title and multiplayer screens this also opens the panel. |
| **Shift + I** | Open the panel from the title screen, multiplayer list or gameplay. |
| **Esc** | Return to the previous screen. |

Rebind the keyboard shortcut under **Options → Controls → Key Binds → Legacy Network Engine**. If another mod uses I, give one of them a different key. Settings persist in `config/legacy-network.properties`.

## What changes

A different endpoint can give you a shorter connection when the network offers alternatives. With just one address the mod cannot find a better route. A server-list sample can reflect a proxy and can differ from match latency. During gameplay the panel displays your server-reported player-list ping. Changing the region during a match sets the preference for your next comparison.

The mod does not switch servers in the background, change the current connection, send extra probes, rewrite gameplay packets, simulate lower ping, or run a VPN. It collects no telemetry. There is no guaranteed millisecond reduction.

## Build and test

Use JDK 21, Python 3.10+ and curl. Run `python build.py` at the repository root. The build downloads checksum-pinned dependencies, runs the selection and settings tests, and writes the remapped JAR to `build/`. The included Linux smoke test launches Fabric under Xvfb and checks opening and toggling the menu. The Minecraft client is not distributed in the mod.

[Report an issue](https://github.com/testmaster7/Legacy-Network-Engine/issues) · [discord.gg/1989xcpvp](https://discord.gg/1989xcpvp)
