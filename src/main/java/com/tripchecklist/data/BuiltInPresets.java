package com.tripchecklist.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.gameval.ItemID;

public final class BuiltInPresets
{
	private static final List<TripChecklist> PRESETS = Collections.unmodifiableList(Arrays.asList(
		// Farm Runs (3)
		TripChecklist.builder()
			.id("preset-herb-run")
			.name("Herb Run")
			.category(ChecklistCategory.FARM_RUNS)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(60)
			.minFreeSlots(6)
			.notes("8-patch herb run. Auto-selects your best usable compost and herb seeds plus optional Farmer's or Graceful outfit and patch teleports.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Seed Dibber", ItemID.DIBBER, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Secateurs", ItemGroup.SECATEURS, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Compost (Bottomless or 8 Buckets)", ItemGroup.COMPOST, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Herb Seeds", ItemGroup.HERB_SEEDS, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Farmer's Outfit (4 pcs)", ItemGroup.FARMERS_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Seed Box", ItemGroup.SEED_BOX, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Ectophial", ItemID.ECTOPHIAL, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Explorer's Ring", ItemGroup.EXPLORERS_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ardougne Cloak", ItemGroup.ARDOUGNE_CLOAK, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Xeric's / Book of the Dead", ItemGroup.KOUREND_TELEPORT, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-tree-run")
			.name("Tree & Fruit Tree Run")
			.category(ChecklistCategory.FARM_RUNS)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.STANDARD)
			.minRunEnergy(60)
			.minFreeSlots(4)
			.notes("Wood & fruit tree run. Bring saplings, coins (200 gp per farmer cut), compost or farmer payment, and city/spirit tree teleports.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Rake", ItemID.RAKE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Tree / Fruit Saplings", ItemGroup.TREE_SAPLINGS, 5, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Coins (Farmer tree cutting)", ItemID.COINS, 2000, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Compost (Bottomless or Buckets)", ItemGroup.COMPOST, 5, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Farmer's Outfit (4 pcs)", ItemGroup.FARMERS_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.rune("Law Runes", ItemID.LAWRUNE, 10, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-birdhouse-run")
			.name("Birdhouse Run (Fossil Island)")
			.category(ChecklistCategory.FARM_RUNS)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(50)
			.minFreeSlots(8)
			.notes("4 birdhouses on Fossil Island. Recommends the highest birdhouse/log tier unlocked for your Hunter & Crafting levels.")
			.items(Arrays.asList(
				ChecklistItem.group("Digsite Pendant", ItemGroup.DIGSITE_PENDANT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Logs or Built Birdhouses", ItemGroup.BIRDHOUSE_MATERIALS, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hop Seeds (40 total)", ItemGroup.HOP_SEEDS, 40, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hammer", ItemGroup.HAMMER_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Chisel", ItemID.CHISEL, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Clockwork (if starting fresh)", ItemID.POH_CLOCKWORK_MECHANISM, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ring of Endurance", ItemGroup.RING_OF_ENDURANCE, 1, ItemSlotScope.EQUIPMENT, true)
			))
			.build(),

		// Slayer (4)
		TripChecklist.builder()
			.id("preset-slayer-basic")
			.name("Slayer Task (Basic Supplies)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.notes("Core Slayer setup without fixed armor slots — verifies Slayer Helm, potions, food, emergency teleport, and optional Bonecrusher, Ash Sanctifier, Herb Sack, and Cannon.")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combat / Ranging / Mage Boost", ItemGroup.COMBAT_BOOST, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Slayer Bracelet", ItemGroup.SLAYER_BRACELET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Slayer Ring", ItemGroup.SLAYER_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Gem Bag", ItemGroup.GEM_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Dwarf Multicannon (4 parts)", ItemGroup.DWARF_CANNON_PARTS, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Cannonballs", ItemGroup.CANNONBALLS, 500, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-slayer-general")
			.name("Slayer Task (Melee)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.minSpecPercent(100)
			.notes("Account-aware Melee Slayer gear (worn BiS for your Attack/Strength/Defence) plus Slayer utility and supplies.")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Weapon", ItemGroup.MELEE_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Body", ItemGroup.MELEE_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Legs", ItemGroup.MELEE_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Off-hand", ItemGroup.MELEE_OFFHAND, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Melee Amulet", ItemGroup.MELEE_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Cape", ItemGroup.MELEE_CAPE, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Melee Gloves", ItemGroup.MELEE_GLOVES, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Melee Boots", ItemGroup.MELEE_BOOTS, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Melee Ring", ItemGroup.MELEE_RING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Rada's Blessing", ItemGroup.RADAS_BLESSING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combat Boost", ItemGroup.SUPER_COMBAT, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Special Attack Weapon", ItemGroup.SPEC_WEAPON, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Slayer Bracelet", ItemGroup.SLAYER_BRACELET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Slayer Ring", ItemGroup.SLAYER_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Dwarf Multicannon (4 parts)", ItemGroup.DWARF_CANNON_PARTS, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Cannonballs", ItemGroup.CANNONBALLS, 500, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-slayer-ranged")
			.name("Slayer Task (Ranged / Cannon)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.checkRangedAmmo(true)
			.notes("Account-aware Ranged Slayer gear with Ammo Slot check, optional Dwarf Multicannon + Cannonballs, and Slayer utilities.")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Weapon", ItemGroup.RANGED_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Body", ItemGroup.RANGED_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Legs", ItemGroup.RANGED_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Off-hand", ItemGroup.RANGED_OFFHAND, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Amulet", ItemGroup.RANGED_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Cape / Quiver", ItemGroup.RANGED_CAPE, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Gloves", ItemGroup.RANGED_GLOVES, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Boots", ItemGroup.RANGED_BOOTS, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Ring", ItemGroup.RANGED_RING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Ranging / Bastion Potion", ItemGroup.RANGING_POTION, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Dwarf Multicannon (4 parts)", ItemGroup.DWARF_CANNON_PARTS, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Cannonballs", ItemGroup.CANNONBALLS, 500, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Slayer Bracelet", ItemGroup.SLAYER_BRACELET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Slayer Ring", ItemGroup.SLAYER_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-slayer-burst")
			.name("Slayer Burst / Barrage (Ancients)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANCIENT)
			.minPrayerPercent(95)
			.notes("Verifies Ancient Spellbook, worn Slayer Helm + Magic BiS gear, prayer potions, and burst/barrage runes (including Rune Pouch).")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Weapon", ItemGroup.MAGIC_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Robe Top", ItemGroup.MAGIC_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Robe Bottom", ItemGroup.MAGIC_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Amulet", ItemGroup.MAGIC_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic God Cape", ItemGroup.MAGIC_CAPE, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Magic Gloves / Bracelet", ItemGroup.MAGIC_GLOVES, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Magic Boots", ItemGroup.MAGIC_BOOTS, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.rune("Death Runes", ItemID.DEATHRUNE, 400, false),
				ChecklistItem.group("Water Runes / Source", ItemGroup.WATER_RUNE_SOURCE, 800, ItemSlotScope.ANY, false, true),
				ChecklistItem.rune("Chaos Runes (Burst)", ItemID.CHAOSRUNE, 800, true),
				ChecklistItem.rune("Blood Runes (Barrage)", ItemID.BLOODRUNE, 400, true),
				ChecklistItem.group("Saturated / Imbued Heart", ItemGroup.MAGIC_BOOST_HEART, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Slayer Bracelet", ItemGroup.SLAYER_BRACELET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false)
			))
			.build(),

		// Bossing (6)
		TripChecklist.builder()
			.id("preset-bossing-basic")
			.name("Bossing — Basic Supplies")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minRunEnergy(80)
			.minSpecPercent(100)
			.notes("Core PvM supplies for any combat style without fixed armor slots — potions, food, emergency teleport, plus optional Brews, Antivenom, Bonecrusher, Ash Sanctifier, and Thralls.")
			.items(Arrays.asList(
				ChecklistItem.group("Combat / Ranging / Mage Boost", ItemGroup.COMBAT_BOOST, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Combo Food (Karambwan)", ItemGroup.COMBO_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Saradomin Brew", ItemGroup.SARADOMIN_BREW, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Special Attack Weapon", ItemGroup.SPEC_WEAPON, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Book of the Dead (Thralls)", ItemID.BOOK_OF_THE_DEAD, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-general")
			.name("Bossing — Melee")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minRunEnergy(80)
			.minSpecPercent(100)
			.notes("Account-aware Melee PvM loadout selecting your best usable gear from bank and stats, plus spec weapon, potions, and optional Bonecrusher/Ash Sanctifier.")
			.items(Arrays.asList(
				ChecklistItem.group("Melee Helm", ItemGroup.MELEE_HEAD, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Weapon", ItemGroup.MELEE_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Body", ItemGroup.MELEE_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Legs", ItemGroup.MELEE_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Off-hand", ItemGroup.MELEE_OFFHAND, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Melee Amulet", ItemGroup.MELEE_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Cape", ItemGroup.MELEE_CAPE, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Gloves", ItemGroup.MELEE_GLOVES, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Boots", ItemGroup.MELEE_BOOTS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Melee Ring", ItemGroup.MELEE_RING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Special Attack Weapon", ItemGroup.SPEC_WEAPON, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Super / Divine Combat", ItemGroup.SUPER_COMBAT, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combo Food (Karambwan)", ItemGroup.COMBO_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Book of the Dead (Thralls)", ItemID.BOOK_OF_THE_DEAD, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-ranged")
			.name("Bossing — Ranged")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minRunEnergy(80)
			.minSpecPercent(100)
			.checkRangedAmmo(true)
			.notes("Account-aware Ranged PvM loadout with automatic Ammo Slot check (skips self-contained Blowpipe / Bowfa / Crystal Bow).")
			.items(Arrays.asList(
				ChecklistItem.group("Ranged Helm", ItemGroup.RANGED_HEAD, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Weapon", ItemGroup.RANGED_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Body", ItemGroup.RANGED_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Legs", ItemGroup.RANGED_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Off-hand", ItemGroup.RANGED_OFFHAND, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranged Amulet", ItemGroup.RANGED_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Cape / Quiver", ItemGroup.RANGED_CAPE, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Gloves", ItemGroup.RANGED_GLOVES, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Boots", ItemGroup.RANGED_BOOTS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Ranged Ring", ItemGroup.RANGED_RING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ranging / Bastion Potion", ItemGroup.RANGING_POTION, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combo Food (Karambwan)", ItemGroup.COMBO_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Book of the Dead (Thralls)", ItemID.BOOK_OF_THE_DEAD, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-magic")
			.name("Bossing — Magic")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minRunEnergy(80)
			.notes("Account-aware Magic PvM loadout selecting your best usable owned staff/wand, robes, God cape, heart, and supplies.")
			.items(Arrays.asList(
				ChecklistItem.group("Magic Hat", ItemGroup.MAGIC_HEAD, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Weapon", ItemGroup.MAGIC_WEAPON, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Robe Top", ItemGroup.MAGIC_BODY, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Robe Bottom", ItemGroup.MAGIC_LEGS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Off-hand", ItemGroup.MAGIC_OFFHAND, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Magic Amulet", ItemGroup.MAGIC_AMULET, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic God Cape", ItemGroup.MAGIC_CAPE, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Gloves / Bracelet", ItemGroup.MAGIC_GLOVES, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Boots", ItemGroup.MAGIC_BOOTS, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Magic Ring", ItemGroup.MAGIC_RING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Saturated / Imbued Heart", ItemGroup.MAGIC_BOOST_HEART, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Bonecrusher / Necklace", ItemGroup.BONECRUSHER, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Ash Sanctifier", ItemID.ASH_SANCTIFIER, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Book of the Dead (Thralls)", ItemID.BOOK_OF_THE_DEAD, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, false)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-dragon")
			.name("Dragon Bossing (Vorkath / KBD / Rune Drags)")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minSpecPercent(100)
			.notes("Ensures Antifire, Antivenom/Antipoison, and optional Dragonfire Shield & spec weapon are never left in the bank.")
			.items(Arrays.asList(
				ChecklistItem.group("Antifire Potion", ItemGroup.ANTIFIRE, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Dragonfire Shield / Ward", ItemGroup.DRAGONFIRE_SHIELD, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Special Attack Weapon", ItemGroup.SPEC_WEAPON, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Combat / Ranging Boost", ItemGroup.COMBAT_BOOST, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-barrows")
			.name("Barrows Run")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.minRunEnergy(70)
			.notes("Spade, Magic weapon (plus optional Ranged switch for Ahrim), prayer potions, food, and optional Strange Old Lockpick & Morytania Legs.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Magic Weapon", ItemGroup.MAGIC_WEAPON, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Ranged Weapon (for Ahrim)", ItemGroup.RANGED_WEAPON, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Barrows Teleport", ItemID.TELETAB_BARROWS, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Strange Old Lockpick", ItemGroup.STRANGE_OLD_LOCKPICK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Morytania Legs (50% extra runes)", ItemGroup.MORYTANIA_LEGS, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		// Clues (1)
		TripChecklist.builder()
			.id("preset-clue-hunting")
			.name("Clue Scroll Hunting")
			.category(ChecklistCategory.CLUES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.STANDARD)
			.minRunEnergy(70)
			.minFreeSlots(6)
			.notes("Spade, Standard Spellbook, clue teleport jewelry, optional Graceful outfit, fairy staff, weapon for wizards, and law runes.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.rune("Law Runes", ItemID.LAWRUNE, 25, false),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Games Necklace", ItemGroup.GAMES_NECKLACE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Amulet of Glory", ItemGroup.AMULET_OF_GLORY, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Dramen / Lunar Staff", ItemGroup.FAIRY_STAFF, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ardougne Cloak", ItemGroup.ARDOUGNE_CLOAK, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Skills Necklace", ItemGroup.SKILLS_NECKLACE, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Necklace of Passage", ItemGroup.NECKLACE_OF_PASSAGE, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Weapon (for wizards)", ItemGroup.MELEE_WEAPON, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Food (for wizard fights)", ItemGroup.HARD_FOOD, 4, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		// Skilling (6)
		TripChecklist.builder()
			.id("preset-skilling-woodcutting")
			.name("Woodcutting / Forestry Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(12)
			.notes("All 1H & 2H felling axes plus optional Lumberjack/Forestry outfit, Forestry Kit/Basket, Log Basket, Knife, Tinderbox, and Strung Rabbit Foot.")
			.items(Arrays.asList(
				ChecklistItem.group("Axe (1H or 2H Felling)", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Lumberjack / Forestry Outfit (4 pcs)", ItemGroup.LUMBERJACK_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Forestry Kit / Basket", ItemGroup.FORESTRY_KIT, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Log / Forestry Basket", ItemGroup.LOG_BASKET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Knife (Fletching logs)", ItemID.KNIFE, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Tinderbox (Bonfires / FM)", ItemID.TINDERBOX, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Strung Rabbit Foot (Bird nests)", ItemID.HUNTING_STRUNG_RABBIT_FOOT, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-mining")
			.name("Mining Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(12)
			.notes("Best usable Pickaxe plus optional Prospector/Varrock Armour outfit, Celestial Ring, Charged Glory, Gem Bag, and Coal Bag.")
			.items(Arrays.asList(
				ChecklistItem.group("Pickaxe (Best Usable)", ItemGroup.PICKAXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Prospector / Varrock Outfit (4 pcs)", ItemGroup.PROSPECTOR_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Celestial Ring / Signet", ItemGroup.CELESTIAL_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Amulet of Glory (Gem boost)", ItemGroup.AMULET_OF_GLORY, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Gem Bag", ItemGroup.GEM_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Coal Bag", ItemGroup.COAL_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-fishing")
			.name("Fishing Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(12)
			.notes("Matches Harpoons, Rods, Nets, Pots, and Karambwan Vessels plus optional Angler/Spirit Angler outfit, Fish Barrel/Sack Barrel, Tackle Box, Rada's Blessing, and Knife.")
			.items(Arrays.asList(
				ChecklistItem.group("Fishing Tool (Harpoon / Rod / Net / Pot)", ItemGroup.FISHING_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Angler / Spirit Angler Outfit (4 pcs)", ItemGroup.ANGLER_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Fish Barrel / Sack Barrel", ItemGroup.FISH_BARREL, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Tackle Box", ItemID.TACKLE_BOX, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rada's Blessing (Extra catch)", ItemGroup.RADAS_BLESSING, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.exact("Knife (Barb / Aerial / Eels)", ItemID.KNIFE, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-runecraft")
			.name("Runecrafting Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(70)
			.notes("Verifies best usable Essence Pouch, Pure or Daeyalt Essence, and optional Raiments of the Eye, Ring of the Elements, Ring of Endurance, Stamina, and Rune Pouch.")
			.items(Arrays.asList(
				ChecklistItem.group("Essence Pouch", ItemGroup.ESSENCE_POUCH, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Pure / Daeyalt Essence", ItemGroup.RUNECRAFT_ESSENCE, 20, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Raiments of the Eye (4 pcs)", ItemGroup.RAIMENTS_OF_THE_EYE, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ring of the Elements", ItemGroup.RING_OF_THE_ELEMENTS, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ring of Endurance", ItemGroup.RING_OF_ENDURANCE, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch (NPC Contact)", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-hunter")
			.name("Hunter Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Matches Box Traps, Bird Snares, Butterfly Nets, Noose Wand, and Teasing Stick plus optional Guild Hunter outfit, Huntsman's Kit, and Graceful.")
			.items(Arrays.asList(
				ChecklistItem.group("Hunter Traps / Net", ItemGroup.HUNTER_TOOL, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Guild Hunter Outfit (4 pcs)", ItemGroup.GUILD_HUNTER_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.exact("Huntsman's Kit", ItemID.HUNTSMANS_KIT, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-thieving")
			.name("Thieving Trip (Pickpocket / Stalls)")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Food plus optional Rogue Outfit (double pickpocket loot), Dodgy Necklaces, Ardougne Cloak, and Rune Pouch for Shadow Veil.")
			.items(Arrays.asList(
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Rogue Outfit (5 pcs)", ItemGroup.ROGUE_OUTFIT, 5, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.exact("Dodgy Necklace", ItemID.DODGY_NECKLACE, 3, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ardougne Cloak (Pickpocket boost)", ItemGroup.ARDOUGNE_CLOAK, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Rune Pouch (Shadow Veil)", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		// Minigames (7)
		TripChecklist.builder()
			.id("preset-minigame-gotr")
			.name("Guardians of the Rift (GOTR)")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(18)
			.notes("Pickaxe, Chisel, and Essence Pouch plus optional Raiments of the Eye, Abyssal Lantern, Varrock Armour (extra fragments), and Rune Pouch (NPC Contact).")
			.items(Arrays.asList(
				ChecklistItem.group("Pickaxe (Best Usable)", ItemGroup.PICKAXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Chisel", ItemID.CHISEL, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Essence Pouch", ItemGroup.ESSENCE_POUCH, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Raiments of the Eye (4 pcs)", ItemGroup.RAIMENTS_OF_THE_EYE, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Abyssal Lantern", ItemGroup.ABYSSAL_LANTERN, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Prospector / Varrock Armour", ItemGroup.PROSPECTOR_OUTFIT, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Rune Pouch (NPC Contact)", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-mahogany-homes")
			.name("Mahogany Homes")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.STANDARD)
			.minRunEnergy(70)
			.notes("Saw/Amy's Saw, Hammer/Imcando Hammer, Planks, and Steel Bars plus optional Plank Sack, Carpenter's Outfit, Graceful, and city teleport runes.")
			.items(Arrays.asList(
				ChecklistItem.group("Hammer (Normal / Imcando)", ItemGroup.HAMMER_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Saw (Normal / Amy's Saw)", ItemGroup.SAW_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Planks (Best Usable Tier)", ItemGroup.PLANKS, 16, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Steel Bars", ItemID.STEEL_BAR, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Plank Sack", ItemID.PLANK_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Carpenter's Outfit (4 pcs)", ItemGroup.CARPENTER_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.rune("Law Runes", ItemID.LAWRUNE, 25, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Xeric's / Book of the Dead", ItemGroup.KOUREND_TELEPORT, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-wintertodt")
			.name("Wintertodt")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(10)
			.notes("Axe, Knife, Hammer, Tinderbox/Bruma Torch, and Food plus optional Pyromancer Outfit and Games Necklace. Remember 4 warm clothing pieces.")
			.items(Arrays.asList(
				ChecklistItem.group("Axe (Best Usable)", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Tinderbox / Bruma Torch", ItemGroup.TINDERBOX_OR_TORCH, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Knife (Fletching kindling)", ItemID.KNIFE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hammer (Repairing braziers)", ItemGroup.HAMMER_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Food (Wine / Cake / Brews / Fish)", ItemGroup.WINTERTODT_FOOD, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Pyromancer Outfit (4 pcs)", ItemGroup.PYROMANCER_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Games Necklace", ItemGroup.GAMES_NECKLACE, 1, ItemSlotScope.ANY, true)
			))
			.reminders(Collections.singletonList("Wearing 4 pieces of warm clothing"))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-tempoross")
			.name("Tempoross")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minFreeSlots(12)
			.notes("Harpoon, Hammer/Imcando Hammer, Rope (not needed with Spirit Angler), and Buckets plus optional Angler/Spirit Angler Outfit and Fish Barrel.")
			.items(Arrays.asList(
				ChecklistItem.group("Harpoon (Best Usable)", ItemGroup.HARPOON, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Hammer (Normal / Imcando)", ItemGroup.HAMMER_TOOL, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Rope (Skip if Spirit Angler)", ItemID.ROPE, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Empty Buckets (For fires)", ItemID.BUCKET_EMPTY, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Angler / Spirit Angler Outfit (4 pcs)", ItemGroup.ANGLER_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Fish Barrel / Sack Barrel", ItemGroup.FISH_BARREL, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-blast-furnace")
			.name("Blast Furnace")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(70)
			.minFreeSlots(18)
			.notes("Ice Gloves (or Smiths Gloves (i)), Stamina Potions, and Coins for coffer plus optional Goldsmith Gauntlets, Coal Bag, and Graceful Outfit.")
			.items(Arrays.asList(
				ChecklistItem.group("Ice Gloves / Smiths Gloves (i)", ItemGroup.ICE_GLOVES_OR_SMITHS, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Goldsmith Gauntlets (Gold bars)", ItemID.GAUNTLETS_OF_GOLDSMITHING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Coal Bag (Steel+ bars)", ItemGroup.COAL_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Coins (Coffer upkeep)", ItemID.COINS, 72000, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Ring of Endurance", ItemGroup.RING_OF_ENDURANCE, 1, ItemSlotScope.EQUIPMENT, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-sepulchre")
			.name("Hallowed Sepulchre")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(80)
			.minFreeSlots(8)
			.notes("Graceful/Agility gear, optional Hallowed tools, Strange Old Lockpick, Hammer/Saw/Planks for bridges, Mithril Grapple, Stamina, and Food.")
			.items(Arrays.asList(
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 2, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Strange Old Lockpick", ItemGroup.STRANGE_OLD_LOCKPICK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Hallowed Ring", ItemID.HALLOWED_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Hallowed Symbol", ItemID.HALLOWED_SYMBOL, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Hammer (Normal / Hallowed)", ItemGroup.HAMMER_TOOL, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Saw (Normal / Amy's Saw)", ItemGroup.SAW_TOOL, 1, ItemSlotScope.ANY, true),
				ChecklistItem.exact("Mithril Grapple", ItemID.XBOWS_GRAPPLE_TIP_BOLT_MITHRIL_ROPE, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ring of Endurance", ItemGroup.RING_OF_ENDURANCE, 1, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-minigame-tithe-farm")
			.name("Tithe Farm")
			.category(ChecklistCategory.MINIGAMES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(80)
			.notes("Spade, Seed Dibber, and Watering Cans (or Gricoller's Can) plus optional Farmer's Outfit, Graceful, Stamina Potion, and Lunar Humidify Rune Pouch.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Seed Dibber", ItemID.DIBBER, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Watering Cans (or Gricoller's Can)", ItemGroup.WATERING_CAN, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Farmer's Outfit (4 pcs)", ItemGroup.FARMERS_OUTFIT, 4, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Graceful Outfit (6 pcs)", ItemGroup.GRACEFUL_OUTFIT, 6, ItemSlotScope.EQUIPMENT, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Rune Pouch (Humidify)", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build()
	));

	private BuiltInPresets()
	{
	}

	public static List<TripChecklist> all()
	{
		return PRESETS;
	}
}
