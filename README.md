# PreUse Utilities

Client-side Fabric mod for **Minecraft 1.21.11** and **26.1 – 26.4** featuring customizable ground item scaling, silent drop protection, and built-in custom skyboxes with time override.

## Supported Minecraft Versions

- `1.21.11`
- `26.1`, `26.1.1`, `26.1.2`
- `26.2`
- `26.3`
- `26.4`

## Features

### Clean Tabbed Menu (Right Shift)
- Press **Right Shift** (`RSHIFT`) in-game or while inside your inventory and container screens to open the **PreUse Utilities** menu.
- Static, native Vanilla-style dark translucent panel with 3 tabs: **Item Utilities**, **Drop Tweaks**, and **Custom Skies**.
- Rebindable in **Options → Controls → Key Binds** under the **PreUse Utilities** category.

### Item Utilities (Enlarge Ground Items)
- Master **Enlarge: ON / OFF** toggle, search bar (display name or item ID), and **Show: All / Selected** filter.
- Per-item **ON / OFF** toggle and scale slider from **1.00x to 5.00x** in **0.25x** steps (defaults to **2.00x**).
- Purely visual scaling applied during rendering — normal Vanilla ground rotation and bobbing animations remain completely intact.

### Drop Tweaks (Drop Protection)
- Master **Protection: ON / OFF** toggle, search bar, and **Show: All / Selected** filter.
- Per-item **Blocked / Allowed** toggle matching by item type only (ignoring enchantments, custom names, and NBT/components).
- Silently blocks dropping protected items via `Q`, `Ctrl + Q`, and clicking/dragging items outside inventory or container screens (Survival and Creative).

### Custom Skies
- Built-in cubemap skybox renderer with bundled textures inside `assets/preuseutilities/textures/sky/` (no external resource packs required).
- Includes **Vanilla / Off** plus 8 selectable skies:
  1. **Galaxy** (`GALAXY`)
  2. **Milky Way** (`MILKY_WAY`)
  3. **Beautiful Sunset** (`BEAUTIFUL_SUNSET`)
  4. **Aurora** (`AURORA`)
  5. **Anime Clouds** (`ANIME_CLOUDS`)
  6. **Crimson Night** (`CRIMSON_NIGHT`)
  7. **Cyberpunk** (`CYBERPUNK`)
  8. **Neon Night** (`NEON_NIGHT`)
- **Time Override**: Client-side toggle + `0–24000` tick slider (plus quick **Sunrise / Noon / Sunset / Night** presets) to lock the visual world time regardless of server time.

## Configuration

All settings and item lists are saved when you close the menu (and when the game exits) to:

```text
<minecraft-instance>/config/preuseutilities.json
```

If the file can't be read (for example after a manual edit with a typo), the mod backs it up to `preuseutilities.json.bak` before falling back to defaults, so your settings aren't lost.

Example format:

```json
{
  "enlargeEnabled": true,
  "dropProtectionEnabled": true,
  "customSky": "VANILLA",
  "timeOverrideEnabled": false,
  "timeOverrideTicks": 18000,
  "itemScales": {
    "minecraft:diamond": 2.0
  },
  "blockedItems": [
    "minecraft:diamond_sword"
  ]
}
```

Allowed `customSky` values: `VANILLA`, `GALAXY`, `MILKY_WAY`, `BEAUTIFUL_SUNSET`, `AURORA`, `ANIME_CLOUDS`, `CRIMSON_NIGHT`, `CYBERPUNK`, `NEON_NIGHT`.

## Requirements

- **Minecraft `1.21.11`:** Fabric Loader `>= 0.18.0`, Fabric API, Java `21` or newer
- **Minecraft `26.1 – 26.4`:** Fabric Loader `>= 0.18.4`, Fabric API, Java `25` or newer

## Installation

1. Install Fabric Loader for your Minecraft version (`1.21.11` or `26.1`–`26.4`).
2. Place the matching `preuseutilities-1.3.1+mc<version>.jar` and the Fabric API jar into your `.minecraft/mods/` folder.
3. Launch Minecraft.

## Building from Source

Build a single target using `-Ptarget_mc=<version>` (`1.21.11`, `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`, or `26.4`):

```powershell
.\gradlew.bat build "-Ptarget_mc=26.4"
```

Or build all 7 Minecraft versions at once (outputs all jars into `build/releases/`):

```powershell
.\build-all.ps1
```

## Contributors

- **PreUse / 833K-cpu** — [https://github.com/833K-cpu](https://github.com/833K-cpu)

## Modrinth & Compatibility Notes

- **Environment:** Client-side only (`"environment": "client"`). Do not install on dedicated servers; safe to use on multiplayer servers such as SMPs.
- **Known Limitations:** Drop protection cancels client-side drop actions (`Q`, `Ctrl + Q`, and dragging/clicking outside containers). Items can still leave your inventory through server-side events such as player death or closing a container (like a crafting table) while your inventory is full.
