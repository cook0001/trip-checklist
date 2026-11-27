# Trip Checklist

An account-aware pre-trip readiness checklist plugin for RuneLite covering **Farm & Birdhouse Runs**, **Bossing (Melee, Ranged, Magic, Dragon)**, **Slayer**, **Clue Scrolls**, **Skilling**, and custom loadouts.

## Features

- **Account-Aware Best-in-Slot Presets:** Ships with 15 built-in presets (Herb Run, Birdhouse Run, Melee/Burst Slayer, Melee/Ranged/Magic/Dragon Bossing, Clue Hunting, Woodcutting/Forestry, Mining, Fishing, Runecrafting, Hunter, and Thieving) that read your live skill levels, F2P/P2P world status, and bank contents to recommend and highlight your best usable owned tier across tools, combat gear ladders, skilling outfits, potions, food, compost, essence pouches, and birdhouse logs.
- **One-Click Loadout Capture & JSON Sharing:** Click **Capture** to turn your current worn gear, inventory, carried Rune Pouch runes, and active spellbook into an editable custom checklist, or copy and import checklists as JSON.
- **Full Pre-Trip Verification:** Verifies worn equipment, inventory items, carried Rune Pouch contents (standard and Divine Rune Pouch), active spellbook, and optional Prayer / Run Energy / Special Attack thresholds.
- **Comprehensive Item Variant Matching:** Matches Forestry 2H felling axes, Forestry Kit and Forestry Basket (worn or inventory), open and closed bags/sacks/barrels, all 60 Slayer Helmet variants (standard, NMZ, Soul Wars, Emir's Arena), potion doses, teleport jewelry charges, and unlimited variants (filled Bottomless Compost Bucket, Eternal Slayer Ring, Colossal Pouch).
- **Open-Bank Highlights & Compact HUD:** Outlines only your best usable owned item (configurable) in the open bank with `-N` missing quantity badges while ignoring empty bank placeholders, shows live `Using` / `Bank BiS` / `BiS` labels in the sidebar (adapting cleanly for UIMs), and includes a compact on-screen HUD with right-click deselect.

## Building & Running Locally

Requires **Java 11** (Eclipse Temurin 11 recommended).

```bash
./gradlew test
./gradlew run
```

To log in with a Jagex Account on the development client, follow the [RuneLite Using Jagex Accounts guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).
