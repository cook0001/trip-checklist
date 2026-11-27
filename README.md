# Trip Checklist

A pre-trip readiness checklist plugin for RuneLite covering **Farm & Birdhouse Runs**, **Bossing**, **Slayer**, **Clue Scrolls**, **Skilling**, and custom loadouts.

## Features

- **Curated Presets & Custom Checklists:** Ships with 10 built-in OSRS presets (Herb Run, Birdhouse Run, Slayer Task, Slayer Burst/Barrage, General Bossing, Dragon Bossing, Clue Scroll Hunting, Woodcutting, Mining, and Runecrafting) plus unlimited custom checklists with JSON copy/import.
- **One-Click Loadout Capture:** Click **Capture** to turn your current worn gear, inventory, carried Rune Pouch runes, and active spellbook into a reusable custom checklist, automatically smart-grouping potions, charged teleport jewelry, and tools.
- **Full Pre-Trip Verification:** Verifies worn equipment, inventory items, carried Rune Pouch contents (standard and Divine Rune Pouch), active spellbook, and optional Prayer / Run Energy / Special Attack thresholds.
- **Smart Item Groups:** Recognizes flexible item families including any dose of Prayer/Restore/Stamina/Antivenom/Antifire/Combat potions, charged teleport jewelry, axes/pickaxes/harpoons, Slayer Helm variants, and unlimited variants such as the Bottomless Compost Bucket or Colossal Pouch.
- **Open-Bank Highlights & Compact HUD:** Outlines missing items (and matching group variants) inside your open bank with `-N` missing quantity badges, shows in-bank counts in the sidebar (adapting cleanly for Ultimate Ironmen), and provides an optional on-screen HUD with right-click deselect.

## Building & Running Locally

Requires **Java 11** (Eclipse Temurin 11 recommended).

```bash
./gradlew test
./gradlew run
```

To log in with a Jagex Account on the development client, follow the [RuneLite Using Jagex Accounts guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).
