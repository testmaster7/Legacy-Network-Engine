<p align="center"><img width="124" alt="Legacy Network Engine" src="resources/assets/legacy_network/icon.png"></p>

# Legacy Network Engine

**Minecraft Java 26.3 · Fabric · Client only · Made by testmaster7**

[**Download the 26.3 JAR**](https://github.com/testmaster7/Legacy-Network-Engine/releases/download/v1.0.1-mc26.3/legacy-network-engine-1.0.1%2B26.3.jar) · [Releases](https://github.com/testmaster7/Legacy-Network-Engine/releases) · [Discord](https://discord.gg/1989xcpvp)

Compare the server-list ping of your saved addresses for NAC, NAE, NAW or Miami. The panel offers a **Join** button for the quickest successful response in the selected region. You decide whether to connect. NAC is selected by default.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or later for Minecraft **26.3**. Use Java 25.
2. Put the JAR above and [Fabric API for 26.3](https://modrinth.com/mod/fabric-api/versions?g=26.3&l=fabric) into your instance's mods folder. On the Windows default launcher, use `%appdata%\.minecraft\mods`.
3. Launch the Fabric profile. No server installation is needed.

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

Use JDK 25, Python 3.10+ and curl. Run `python build.py` at the repository root. The build downloads checksum-pinned dependencies, runs the selection and settings tests, and writes the JAR to `build/`. The included Linux smoke test launches Fabric under Xvfb and checks opening and toggling the menu. The Minecraft client is not distributed in the mod.

[Report an issue](https://github.com/testmaster7/Legacy-Network-Engine/issues) · [discord.gg/1989xcpvp](https://discord.gg/1989xcpvp)

[Original Fabric 1.21.11 release](https://github.com/testmaster7/Legacy-Network-Engine/releases/tag/v1.0.0)
