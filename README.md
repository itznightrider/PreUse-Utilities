# PreUse Utilities

Client-side Fabric mod for **Minecraft 1.21.11** featuring customizable ground item scaling, silent drop protection, and built-in custom skyboxes with time override.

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

All settings and item lists are automatically saved to:

```text
<minecraft-instance>/config/preuseutilities.json
```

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

- **Minecraft:** `1.21.11`
- **Mod Loader:** Fabric Loader `>= 0.18.0`
- **Dependencies:** Fabric API
- **Java:** Java `21` or newer

## Installation

1. Install Fabric Loader for Minecraft `1.21.11`.
2. Place `preuseutilities-1.2.0.jar` and the Fabric API jar into your `.minecraft/mods/` folder.
3. Launch Minecraft.

## Building from Source

Run the Gradle wrapper from the project root:

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat build
```

**macOS / Linux:**
```bash
./gradlew build
```

The compiled mod jar will be output to:
```text
build/libs/preuseutilities-1.2.0.jar
```

## Credits

- **Contributors:** [PreUse (@833K-cpu)](https://github.com/833K-cpu)

## Modrinth & Compatibility Notes

- **Environment:** Client-side only (`"environment": "client"`). Do not install on dedicated servers; safe to use on multiplayer servers such as SMPs.
- **Known Limitations:** Drop protection cancels client-side drop actions (`Q`, `Ctrl + Q`, and dragging/clicking outside containers). Items can still leave your inventory through server-side events such as player death or closing a container (like a crafting table) while your inventory is full.
