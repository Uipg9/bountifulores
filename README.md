<p align="center"><img src="src/main/resources/assets/bountifulores/icon.png" width="128" alt="Bountiful Ores icon"></p>

# Bountiful Ores

A small vanilla-plus Fabric mod for **Minecraft 26.3**: ores drop a bit more, like copper does, but less of it. XP scales to match.

| Ore | Vanilla | Bountiful Ores |
|---|---|---|
| Iron, gold | 1 | 1-3 |
| Coal, diamond, emerald, nether quartz | 1 | 1-2 |
| Redstone | 4-5 | 5-7 |
| Lapis | 4-9 | 6-12 |
| Nether gold | 2-6 | 3-8 |
| Copper | 2-5 | unchanged |

- Applies to deepslate variants too. Fortune still stacks on top; Silk Touch still drops the ore block.
- XP: when you mine an XP-dropping ore, there's a chance to roll its vanilla XP once more, sized so XP rises by about as much as the drops do. Iron and gold give more XP through smelting the extra raw ore.
- No new items or blocks. Server-side logic; requires Fabric API.

## Porting

The loot tables in `src/main/resources/data/minecraft/loot_table/blocks` are frozen copies of the **26.3** vanilla tables with a `set_count` added. On every Minecraft port, regenerate the vanilla tables, re-apply the `set_count` modifiers, and re-run the tests (`BountifulOresTest`, plus the client gametest, which checks every table still loads).

```powershell
# Dump vanilla data (needs JDK 25; quote the -D arg in PowerShell)
& "C:\Program Files\Java\jdk-25.0.2\bin\java.exe" "-DbundlerMainClass=net.minecraft.data.Main" -jar ~\.gradle\caches\fabric-loom\<mc_version>\minecraft-server.jar --server --output <dir>
```

## Build (PowerShell)

```powershell
.\gradlew.bat build   # jar in build\libs
```

License: CC0-1.0
