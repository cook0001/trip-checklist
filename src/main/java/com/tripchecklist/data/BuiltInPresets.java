package com.tripchecklist.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.gameval.ItemID;

public final class BuiltInPresets
{
	private static final List<TripChecklist> PRESETS = Collections.unmodifiableList(Arrays.asList(
		TripChecklist.builder()
			.id("preset-herb-run")
			.name("Herb Run")
			.category(ChecklistCategory.FARM_RUNS)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(60)
			.notes("Standard 8-patch herb run loadout. Duplicate to customize patch teleports or seed count.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Seed Dibber", ItemID.DIBBER, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Secateurs (Magic or Normal)", ItemGroup.SECATEURS, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Compost (Bottomless or 8 Buckets)", ItemGroup.COMPOST, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Herb Seeds", ItemGroup.HERB_SEEDS, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Ectophial", ItemID.ECTOPHIAL, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Explorer's Ring", ItemGroup.EXPLORERS_RING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ardougne Cloak", ItemGroup.ARDOUGNE_CLOAK, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Xeric's / Book of the Dead", ItemGroup.KOUREND_TELEPORT, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-birdhouse-run")
			.name("Birdhouse Run (Fossil Island)")
			.category(ChecklistCategory.FARM_RUNS)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minRunEnergy(50)
			.notes("4 birdhouses across Verdant Valley and Mushroom Meadow. Bring 4 logs + chisel/hammer or 4 pre-built birdhouses.")
			.items(Arrays.asList(
				ChecklistItem.group("Digsite Pendant", ItemGroup.DIGSITE_PENDANT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Logs or Built Birdhouses", ItemGroup.BIRDHOUSE_MATERIALS, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hop Seeds (40 total)", ItemGroup.HOP_SEEDS, 40, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Hammer", ItemID.HAMMER, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Chisel", ItemID.CHISEL, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Clockwork (if starting fresh)", ItemID.POH_CLOCKWORK_MECHANISM, 4, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-slayer-general")
			.name("Slayer Task (General)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.minSpecPercent(100)
			.notes("Core Slayer supplies with worn Slayer Helm, prayer potions, food, boost, and emergency teleport.")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combat / Ranging Boost", ItemGroup.COMBAT_BOOST, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Herb Sack", ItemID.SLAYER_HERB_SACK, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Bonecrusher", ItemID.BONECRUSHER, 1, ItemSlotScope.INVENTORY, true),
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
			.notes("Verifies Ancient Spellbook, worn Slayer Helm, prayer potions, and burst/barrage runes (including inside Rune Pouch).")
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.rune("Death Runes", ItemID.DEATHRUNE, 400, false),
				ChecklistItem.rune("Water Runes", ItemID.WATERRUNE, 800, false),
				ChecklistItem.rune("Chaos Runes (Burst)", ItemID.CHAOSRUNE, 800, true),
				ChecklistItem.rune("Blood Runes (Barrage)", ItemID.BLOODRUNE, 400, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-bossing-general")
			.name("Bossing / PvM (General)")
			.category(ChecklistCategory.BOSSING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(95)
			.minRunEnergy(80)
			.minSpecPercent(100)
			.notes("Standard PvM bossing checklist. Duplicate to save boss-specific gear switches and exact spellbook.")
			.items(Arrays.asList(
				ChecklistItem.group("Combat / Ranging Boost", ItemGroup.COMBAT_BOOST, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combo Food (Karambwan)", ItemGroup.COMBO_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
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
			.notes("Ensures Antifire and Antivenom/Antipoison are never left in the bank before dragon trips.")
			.items(Arrays.asList(
				ChecklistItem.group("Antifire Potion", ItemGroup.ANTIFIRE, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combat / Ranging Boost", ItemGroup.COMBAT_BOOST, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-clue-hunting")
			.name("Clue Scroll Hunting")
			.category(ChecklistCategory.CLUES)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.STANDARD)
			.minRunEnergy(70)
			.notes("Spade, Standard Spellbook, common clue jewelry teleports, fairy ring staff, and law runes.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.rune("Law Runes", ItemID.LAWRUNE, 25, false),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Games Necklace", ItemGroup.GAMES_NECKLACE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Amulet of Glory", ItemGroup.AMULET_OF_GLORY, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Dramen / Lunar Staff", ItemGroup.FAIRY_STAFF, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Skills Necklace", ItemGroup.SKILLS_NECKLACE, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Necklace of Passage", ItemGroup.NECKLACE_OF_PASSAGE, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Food (for wizard fights)", ItemGroup.HARD_FOOD, 4, ItemSlotScope.INVENTORY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-woodcutting")
			.name("Woodcutting / Forestry Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Basic Woodcutting check: axe (worn or inventory) plus optional Log Basket and banking ring.")
			.items(Arrays.asList(
				ChecklistItem.group("Axe (Any Tier)", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Log Basket", ItemGroup.LOG_BASKET, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-mining")
			.name("Mining Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Basic Mining check: pickaxe plus optional Gem Bag, Coal Bag, and bank teleport.")
			.items(Arrays.asList(
				ChecklistItem.group("Pickaxe (Any Tier)", ItemGroup.PICKAXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.exact("Gem Bag", ItemID.GEM_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Coal Bag", ItemID.COAL_BAG, 1, ItemSlotScope.INVENTORY, true),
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
			.notes("Verifies Essence Pouch, Pure Essence, and optional Stamina + Ring of Dueling.")
			.items(Arrays.asList(
				ChecklistItem.group("Essence Pouch", ItemGroup.ESSENCE_POUCH, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Pure Essence", ItemID.BLANKRUNE_HIGH, 20, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Rune Pouch (NPC Contact)", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true)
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
