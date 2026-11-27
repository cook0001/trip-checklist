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
			.notes("8-patch herb run. Automatically selects your best usable compost and herb seeds for your Farming level.")
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Seed Dibber", ItemID.DIBBER, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Secateurs", ItemGroup.SECATEURS, 1, ItemSlotScope.ANY, false),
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
			.notes("4 birdhouses on Fossil Island. Recommends the highest birdhouse/log tier unlocked for your Hunter & Crafting levels.")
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
			.name("Slayer Task (Melee)")
			.category(ChecklistCategory.SLAYER)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.minPrayerPercent(90)
			.minSpecPercent(100)
			.notes("Account-aware Melee Slayer gear (worn BiS for your Attack/Strength/Defence) plus core Slayer supplies.")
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
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Food", ItemGroup.HARD_FOOD, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combat Boost", ItemGroup.SUPER_COMBAT, 1, ItemSlotScope.INVENTORY, false),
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
				ChecklistItem.rune("Water Runes", ItemID.WATERRUNE, 800, false),
				ChecklistItem.rune("Chaos Runes (Burst)", ItemID.CHAOSRUNE, 800, true),
				ChecklistItem.rune("Blood Runes (Barrage)", ItemID.BLOODRUNE, 400, true),
				ChecklistItem.group("Rune Pouch", ItemGroup.RUNE_POUCH, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Emergency Teleport", ItemGroup.EMERGENCY_TELEPORT, 1, ItemSlotScope.ANY, false)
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
			.notes("Account-aware Melee PvM loadout selecting your best usable gear from bank and stats, plus bossing supplies.")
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
				ChecklistItem.group("Super / Divine Combat", ItemGroup.SUPER_COMBAT, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Combo Food (Karambwan)", ItemGroup.COMBO_FOOD, 4, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Stamina Potion", ItemGroup.STAMINA_POTION, 1, ItemSlotScope.INVENTORY, true),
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
			.notes("Account-aware Ranged PvM loadout recommending your highest usable owned Ranged gear plus Bastion/Ranging supplies.")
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
			.notes("Account-aware Magic PvM loadout selecting your best usable owned staff/wand, robes, God cape, and supplies.")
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
				ChecklistItem.group("Prayer / Restore Potions", ItemGroup.PRAYER_POTION, 6, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Hard Food", ItemGroup.HARD_FOOD, 10, ItemSlotScope.INVENTORY, false),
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
			.notes("Ensures Antifire, Antivenom/Antipoison, and optional Dragonfire Shield are never left in the bank.")
			.items(Arrays.asList(
				ChecklistItem.group("Antifire Potion", ItemGroup.ANTIFIRE, 2, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Antivenom / Antipoison", ItemGroup.ANTIPOISON_OR_VENOM, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Dragonfire Shield / Ward", ItemGroup.DRAGONFIRE_SHIELD, 1, ItemSlotScope.ANY, true),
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
			.notes("Spade, Standard Spellbook, clue teleport jewelry, fairy ring staff, and law runes.")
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
			.notes("Matches all 1H and 2H felling axes (worn or inventory) plus optional Forestry Kit, Log/Forestry Basket, and bank ring.")
			.items(Arrays.asList(
				ChecklistItem.group("Axe (1H or 2H Felling)", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Forestry Kit / Basket", ItemGroup.FORESTRY_KIT, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Log / Forestry Basket", ItemGroup.LOG_BASKET, 1, ItemSlotScope.ANY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-mining")
			.name("Mining Trip")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Matches all Pickaxes (selecting your best usable tier) plus optional open/closed Gem Bag, Coal Bag, and bank ring.")
			.items(Arrays.asList(
				ChecklistItem.group("Pickaxe (Best Usable)", ItemGroup.PICKAXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Gem Bag", ItemGroup.GEM_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Coal Bag", ItemGroup.COAL_BAG, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.group("Ring of Dueling", ItemGroup.RING_OF_DUELING, 1, ItemSlotScope.ANY, true)
			))
			.build(),

		TripChecklist.builder()
			.id("preset-skilling-fishing")
			.name("Fishing Trip (Harpoon / Barrel)")
			.category(ChecklistCategory.SKILLING)
			.builtIn(true)
			.requiredSpellbook(SpellbookType.ANY)
			.notes("Matches all Harpoons (selecting your best usable tier) plus optional open/closed Fish Barrel and bank teleport.")
			.items(Arrays.asList(
				ChecklistItem.group("Harpoon (Best Usable)", ItemGroup.HARPOON, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Fish Barrel / Sack Barrel", ItemGroup.FISH_BARREL, 1, ItemSlotScope.ANY, true),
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
			.notes("Verifies your best usable Essence Pouch, Pure Essence, and optional Stamina + Ring of Dueling.")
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
