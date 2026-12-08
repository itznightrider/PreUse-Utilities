# PreUse Utilities

Client-side Fabric mod for **Minecraft 1.21.11** featuring customizable ground item scaling and silent drop protection, built with a clean Vanilla Minecraft UI.

## Features

### Menu (Right Shift)
- Press **Right Shift** (`RSHIFT`) in-game or while inside your inventory and other container screens to open the **PreUse Utilities** menu.
- Styled to match Vanilla Minecraft screens.
- Rebindable in **Options → Controls → Key Binds** under the **PreUse Utilities** category.
- Divided into two sections: **Item Utilities** and **Drop Tweaks**.

### Item Utilities (Enlarge Ground Items)
- Searchable list of all Minecraft items (search by display name or item ID, plus a **Show: All / Show: Selected** filter).
- Toggle enlargement per item and configure a fixed scale factor from **1.00x to 5.00x** in **0.25x** steps (defaults to **2.00x**).
- Purely visual scaling applied during rendering — normal Vanilla ground rotation and bobbing animations remain completely intact.
- Master **Enlarge Ground Items: ON / OFF** toggle in the main menu.

### Drop Tweaks (Drop Protection)
- Searchable list of all Minecraft items to toggle **Blocked / Allowed** per item.
- Matches by item type only, ignoring enchantments, custom names, and NBT/components.
- Silently blocks dropping protected items via:
  - Pressing `Q` (single item drop)
  - Pressing `Ctrl + Q` (full stack drop)
  - Clicking or dragging items outside the inventory/container screen (including Survival and Creative screens)
- Master **Drop Protection: ON / OFF** toggle in the main menu.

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
  "itemScales": {
    "minecraft:diamond": 2.0
  },
  "blockedItems": [
    "minecraft:diamond_sword"
  ]
}
```

## Requirements

- **Minecraft:** `1.21.11`
- **Mod Loader:** Fabric Loader `>= 0.18.0`
- **Dependencies:** Fabric API
- **Java:** Java `21` or newer

## Installation

1. Install Fabric Loader for Minecraft `1.21.11`.
2. Place `preuseutilities-1.0.0.jar` and the Fabric API jar into your `.minecraft/mods/` folder.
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
build/libs/preuseutilities-1.0.0.jar
```

## Modrinth & Compatibility Notes

- **Environment:** Client-side only (`"environment": "client"`). Do not install on dedicated servers; safe to use on multiplayer servers such as SMPs.
- **Known Limitations:** Drop protection cancels client-side drop actions (`Q`, `Ctrl + Q`, and dragging/clicking outside containers). Items can still leave your inventory through server-side events such as player death or closing a container (like a crafting table) while your inventory is full.
