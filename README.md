# Trip Checklist

An account-aware pre-trip readiness checklist plugin for RuneLite covering Farm & Birdhouse Runs, Bossing (Melee, Ranged, Magic, Dragon, Barrows), Slayer, Clue Scrolls, Skilling, Minigames, and custom loadouts.

## Features

- 27 Account-Aware Best-in-Slot Presets: Covers Herb Run, Tree & Fruit Tree Run, Birdhouse Run, Basic/Melee/Ranged-Cannon/Burst Slayer, Basic/Melee/Ranged/Magic/Dragon Bossing, Barrows, Clue Hunting, Woodcutting/Forestry, Mining, Fishing, Runecrafting, Hunter, Thieving, Guardians of the Rift, Mahogany Homes, Wintertodt, Tempoross, Blast Furnace, Hallowed Sepulchre, and Tithe Farm. Reads your live skill levels, F2P/P2P world status, and bank contents to recommend and highlight your best usable owned tier across tools, combat gear ladders (including degraded Barrows/Moons, Trouver-locked items, ornament kits, and Avernic/Aranea/Echo boots), skilling outfits, potions, food, compost, saplings, planks, essence pouches, and birdhouse logs.
- Pre-Trip Verification: Verifies worn equipment, inventory items (ignoring noted items), carried Rune Pouch contents (standard and Divine Rune Pouch), active spellbook, Prayer / Run Energy / Special Attack thresholds, minimum free inventory slots, Ranged ammo slot (excluding blessings and skipping self-contained bows/blowpipes/thrown weapons), carried empty/uncharged items (empty Ectophial, empty Bottomless Compost Bucket, unloaded Blowpipe, uncharged DFS/Arclight/Serp Helm/Ring of Shadows, 0-charge teleport jewelry), and checkable manual reminders.
- Per-Account Bank Cache & Banking UX: Remembers your last-seen bank contents per account (skipped on UIM, cleared if bank is emptied) so `Bank BiS` labels stay active across logins and world hops, sorts missing items to the top, lets you click any unsatisfied item card to copy its item name for bank search, includes `Missing Only` and `Optional` quick-toggle pills plus favorite star pins, highlights your best usable owned item in the open bank with `-N` missing quantity badges while skipping empty bank placeholders and Bank Tag Layout ghosts, shows a green Ready - Stop Tracking button once ready, and automatically clears tracking when closing the bank while ready (configurable).
- Item Variant Matching: Matches Forestry 2H felling axes, Forestry Kit and Forestry Basket, open and closed bags/sacks/barrels, all 52 Slayer Helmet variants (standard, NMZ, Soul Wars, Emir's Arena), skilling outfits (skipping already-worn pieces in bank highlights), potion doses, teleport jewelry charges, unlimited variants (filled Bottomless Compost Bucket, Eternal Slayer Ring, Colossal Pouch, Gricoller's Can), and water-rune sources (Kodai wand, elemental/combination staves, Tome of Water, Water/Mist/Mud/Steam runes).
- One-Click Loadout Capture & JSON Sharing: Click Capture to turn your current worn gear, inventory, carried Rune Pouch runes, and active spellbook into an editable custom checklist, or copy and import checklists as JSON.

## Building & Running Locally

Requires Java 11 (Eclipse Temurin 11 recommended).

```bash
./gradlew test
./gradlew run
```

To log in with a Jagex Account on the development client, follow the [RuneLite Using Jagex Accounts guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).
