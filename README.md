# BetterEnd: Before Dawn

An independently maintained port of BetterEnd for **Minecraft 1.20.1**.

Adds new biomes, plants, mobs, structures, and building blocks to the End.

Choose which biomes can generate and adjust their size and frequency in the biome config.

[Modrinth](https://modrinth.com/mod/betterend-forge) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/betterend-forge) · [Issues](https://github.com/Reijin2312/BetterEnd_Forge/issues)

## Supported versions

| Minecraft | Java | Forge source | Fabric source |
| --- | --- | --- | --- |
| 1.20.1 | 17 | [`main`](https://github.com/Reijin2312/BetterEnd_Forge/tree/main) | [`fabric-1.20.1`](https://github.com/Reijin2312/BetterEnd_Forge/tree/fabric-1.20.1) |

Get the file for your loader from [Modrinth](https://modrinth.com/mod/betterend-forge/versions) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/betterend-forge/files). For Quilt, choose a file that explicitly lists Quilt.

## Dependencies

- [BCLib: Before Dawn](https://modrinth.com/mod/bclib-forge)
- [WunderLib: Before Dawn](https://modrinth.com/mod/wunderlib-forge)

Use the Minecraft 1.20.1 build of each dependency for the same loader. Check the selected file for loader-specific dependencies.

For newer Minecraft versions, see [BetterEnd: New Dawn](https://github.com/Reijin2312/BetterEnd-New-Dawn).

## Build from source

Use Java 17 and check out the matching source branch above. Run `./gradlew build` (`gradlew.bat build` on Windows). The JAR is written to `build/libs`.

For local Forge development, the Gradle setup can pick up sibling checkouts at `../BCLib-1.20.1` and `../WunderLib-1.20.1`. See the selected branch’s Gradle settings.

## Credits and license

Based on [the original BetterEnd project](https://github.com/quiqueck/BetterEnd) by the BetterX team and contributors. See [LICENSE](LICENSE) for code licensing.
See [LICENSE.ASSETS](LICENSE.ASSETS) for the asset terms.
