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

## Build (PowerShell)

```powershell
.\gradlew.bat build   # jar in build\libs
```

License: CC0-1.0
