# PreUse Utilities

Client-side Fabric mod for **Minecraft 1.21.11** featuring customizable ground item scaling, silent drop protection, and a themed custom ClickGUI.

## Features

### Modern ClickGUI Menu (Right Shift)
- Press **Right Shift** (`RSHIFT`) in-game or while inside your inventory and container screens to open the custom **PreUse Utilities** ClickGUI.
- Features dark translucent panels, gradient backgrounds, animated hover highlights, smooth scrolling, and collapsible sections (**Item Utilities**, **Drop Tweaks**, **GUI - Design**).
- Rebindable in **Options → Controls → Key Binds** under the **PreUse Utilities** category.

### Item Utilities (Enlarge Ground Items)
- Collapsible section with a master **ON / OFF** toggle switch in the header.
- Built-in search bar (search by display name or item ID) and an **All / Selected** filter pill.
- Per-item toggle switch and smooth horizontal scale slider from **1.00x to 5.00x** in **0.25x** steps (defaults to **2.00x**).
- Purely visual scaling applied during rendering — normal Vanilla ground rotation and bobbing animations remain completely intact.

### Drop Tweaks (Drop Protection)
- Collapsible section with a master **ON / OFF** toggle switch in the header.
- Searchable item list with **All / Selected** filter and **BLOCKED / ALLOWED** pills per item.
- Matches by item type only, ignoring enchantments, custom names, and NBT/components.
- Silently blocks dropping protected items via:
  - Pressing `Q` (single item drop)
  - Pressing `Ctrl + Q` (full stack drop)
  - Clicking or dragging items outside the inventory/container screen (including Survival and Creative screens)

### GUI - Design (10 Built-In Themes)
- Collapsible **GUI - Design** section displaying the currently active theme name in the header and a **5 × 2** grid of live visual preview cards.
- Selecting any card immediately updates panel gradients, borders, accents, and seasonal effects across the entire menu:
  1. **Classic Gray** (`CLASSIC_GRAY`) — Dark gray background with light gray borders and accents
  2. **Neon** (`NEON`) — Deep dark purple/black background with cyan border and cyan/magenta accents
  3. **Wood** (`WOOD`) — Warm brown tones with light tan accents
  4. **Ocean** (`OCEAN`) — Deep sea blue gradient with light blue/royal blue accents
  5. **Nether** (`NETHER`) — Dark crimson/black background with fiery orange/gold accents
  6. **Ender** (`ENDER`) — Deep void purple background with violet/lavender accents
  7. **Emerald** (`EMERALD`) — Dark forest green background with bright emerald accents
  8. **Gold** (`GOLD`) — Dark bronze/brown gradient with bright gold/yellow accents
  9. **Christmas** (`CHRISTMAS`) — Dark pine green background with animated festive top string lights, falling snow particles, and red/white accents
  10. **Winter** (`WINTER`) — Frosty dark blue gradient with hanging icicles along the top border, sparkling stars, falling snow, and icy blue/white accents

## Configuration

All settings, item lists, and the active GUI theme are automatically saved to:

```text
<minecraft-instance>/config/preuseutilities.json
```

Example format:

```json
{
  "enlargeEnabled": true,
  "dropProtectionEnabled": true,
  "guiTheme": "CLASSIC_GRAY",
  "itemScales": {
    "minecraft:diamond": 2.0
  },
  "blockedItems": [
    "minecraft:diamond_sword"
  ]
}
```

Allowed `guiTheme` values: `CLASSIC_GRAY`, `NEON`, `WOOD`, `OCEAN`, `NETHER`, `ENDER`, `EMERALD`, `GOLD`, `CHRISTMAS`, `WINTER`.

## Requirements

- **Minecraft:** `1.21.11`
- **Mod Loader:** Fabric Loader `>= 0.18.0`
- **Dependencies:** Fabric API
- **Java:** Java `21` or newer

## Installation

1. Install Fabric Loader for Minecraft `1.21.11`.
2. Place `preuseutilities-1.1.0.jar` and the Fabric API jar into your `.minecraft/mods/` folder.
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
build/libs/preuseutilities-1.1.0.jar
```

## Modrinth & Compatibility Notes

- **Environment:** Client-side only (`"environment": "client"`). Do not install on dedicated servers; safe to use on multiplayer servers such as SMPs.
- **Known Limitations:** Drop protection cancels client-side drop actions (`Q`, `Ctrl + Q`, and dragging/clicking outside containers). Items can still leave your inventory through server-side events such as player death or closing a container (like a crafting table) while your inventory is full.
