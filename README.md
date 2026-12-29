# Sunlight Power

English | [简体中文](README.zh-CN.md)

A solar power mod for Minecraft 1.20.1 on Fabric.

Mod ID: `sunlight_power`

Author: `Furina-23`

## Installation

1. Use Minecraft 1.20.1 with Java 17. Install Fabric Loader 0.19.5 or later and Fabric API 0.92.12 or later for Minecraft 1.20.1.
2. Download `sunlight_power-fabric-1.20.1-0.2.0.jar` from [GitHub Releases](https://github.com/Furina-23/sunlight_power/releases) and place it in your Minecraft instance’s `mods` folder. Team Reborn Energy is bundled and does not need to be installed separately.

**Back up your worlds before upgrading from an older release.** Items saved under the old solar panel item IDs are no longer recognized. Placed solar panels keep their existing block IDs.

## License

This project is licensed under the GNU General Public License, version 3.0 or later. See [LICENSE](LICENSE).

## UI Texture Credits

The solar panel UI textures are from [SolarFluxReborn](https://github.com/dragon-forge/SolarFluxReborn). The original author granted explicit permission to use and modify these textures.

## Solar Panels and Power Generation

Solar panels come in five tiers: blue, green, red, orange, and gold. The settings `generationPerTick`, `capacity`, and `maxOutputPerSide` define the base values for the blue panel. Each tier doubles those three values relative to the previous tier. Item charging speed does not scale with tier.

| Tier | Default peak generation (FE/tick) | Default capacity (FE) | Default output limit per side (FE/tick) |
| --- | ---: | ---: | ---: |
| I · Blue | 8 | 8,000 | 16 |
| II · Green | 16 | 16,000 | 32 |
| III · Red | 32 | 32,000 | 64 |
| IV · Orange | 64 | 64,000 | 128 |
| V · Gold | 128 | 128,000 | 256 |

Tier I keeps its original crafting recipe. Each of tiers II–V has two crafting table recipes: upgrade a panel from the previous tier, or craft the panel directly using a daylight detector. The item IDs are `sunlight_power:solar_panel_i`, `sunlight_power:solar_panel_ii`, `sunlight_power:solar_panel_iii`, `sunlight_power:solar_panel_iv`, and `sunlight_power:solar_panel_v`.

In the Overworld, panels generate power during daylight when the block directly above them is air and they have a clear view of the sky. Output varies with the time of day. Rain applies `rainMultiplier`; thunderstorms use `thunderMultiplier` instead, without stacking the two multipliers. In other dimensions, panels generate at 25% of their tier’s peak rate regardless of sky access, time of day, or weather. Generation is rounded down to whole energy units.

A full panel cannot store additional energy. On each output side, active transfers and external extraction through the Fabric energy API share the same per-tick limit. The top face does not output energy. AE2 network output has a separate per-tick limit of the same value. Item charging is limited by `chargingSlotRate`.

Energy is stored in whole units. Fractional AE2 requests receive the requested amount when available, but the amount deducted from storage is rounded up. This can cost less than one extra unit per request. Simulated requests do not use energy.
