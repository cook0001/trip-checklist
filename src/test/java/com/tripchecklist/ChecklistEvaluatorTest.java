package com.tripchecklist;

import com.tripchecklist.data.BuiltInPresets;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import com.tripchecklist.logic.ChecklistEvaluator;
import com.tripchecklist.logic.ChecklistEvaluator.BankHighlightHint;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ConditionCheck;
import com.tripchecklist.logic.ChecklistEvaluator.ItemEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ItemStatus;
import com.tripchecklist.logic.LoadoutCapture;
import com.tripchecklist.logic.UnchargedItemDetector;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ChecklistEvaluatorTest
{
	@Test
	public void verifiesSlotScopeSmartGroupsUnlimitedVariantsAndRunePouch()
	{
		TripChecklist checklist = TripChecklist.builder()
			.id("custom-test")
			.name("Burst + Herb Hybrid")
			.category(ChecklistCategory.SLAYER)
			.requiredSpellbook(SpellbookType.ANCIENT)
			.minPrayerPercent(90)
			.minRunEnergy(70)
			.minSpecPercent(100)
			.items(Arrays.asList(
				ChecklistItem.group("Slayer Helmet", ItemGroup.SLAYER_HELM, 1, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Prayer Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Compost", ItemGroup.COMPOST, 8, ItemSlotScope.INVENTORY, false),
				ChecklistItem.rune("Death Runes", ItemID.DEATHRUNE, 500, false),
				ChecklistItem.group("Herb Sack", ItemGroup.HERB_SACK, 1, ItemSlotScope.INVENTORY, true)
			))
			.build();

		Map<Skill, Integer> skills = new EnumMap<>(Skill.class);
		skills.put(Skill.DEFENCE, 70);

		Map<Integer, Integer> invPartial = new HashMap<>();
		invPartial.put(ItemID.SLAYER_HELM_I, 1);
		invPartial.put(ItemID._3DOSEPRAYERRESTORE, 2);
		invPartial.put(ItemID.BOTTOMLESS_COMPOST_BUCKET_FILLED, 1);
		invPartial.put(ItemID.BH_RUNE_POUCH, 1);
		invPartial.put(ItemID.DEATHRUNE, 200);

		Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID._4DOSE2RESTORE, 50);

		PlayerLoadoutSnapshot notReadySnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.bankOpen(true)
			.activeSpellbook(SpellbookType.STANDARD)
			.prayerPercent(85)
			.runEnergyPercent(95)
			.specEnergyPercent(100)
			.skillLevels(skills)
			.inventoryCounts(invPartial)
			.equipmentCounts(Collections.emptyMap())
			.runePouchCounts(Collections.singletonMap(ItemID.DEATHRUNE, 300))
			.bankCounts(bank)
			.build();

		ChecklistEvaluation eval = ChecklistEvaluator.evaluate(checklist, notReadySnap, true);
		assertFalse(eval.isReady());
		assertEquals(ItemStatus.MISSING, eval.getItems().get(0).getStatus());
		assertEquals(ItemStatus.PARTIAL, eval.getItems().get(1).getStatus());
		assertEquals(2, eval.getItems().get(1).getMissingCount());
		assertEquals(50, eval.getItems().get(1).getInBankCount());
		assertEquals(ItemStatus.SATISFIED, eval.getItems().get(2).getStatus());
		assertTrue("Bottomless compost bucket should satisfy full qty 8", eval.getItems().get(2).isSatisfiedByUnlimitedVariant());
		assertEquals("200 inv + 300 rune pouch death runes satisfy 500", ItemStatus.SATISFIED, eval.getItems().get(3).getStatus());
		assertEquals(ItemStatus.OPTIONAL_MISSING, eval.getItems().get(4).getStatus());

		BankHighlightHint restoreHint = eval.getBankHighlight(ItemID._4DOSE2RESTORE);
		assertNotNull(restoreHint);
		assertEquals(2, restoreHint.getMissingCount());
		assertFalse(restoreHint.isOptional());
		assertNull("Satisfied Death Runes must not be highlighted in bank", eval.getBankHighlight(ItemID.DEATHRUNE));
		assertNull("Satisfied Compost must not be highlighted in bank", eval.getBankHighlight(ItemID.BUCKET_ULTRACOMPOST));

		// Soul Wars imbued Slayer Helm + Open Herb Sack + Ancient Spellbook -> READY
		Map<Integer, Integer> invReady = new HashMap<>(invPartial);
		invReady.remove(ItemID.SLAYER_HELM_I);
		invReady.put(ItemID._4DOSE2RESTORE, 2);
		invReady.put(ItemID.SLAYER_HERB_SACK_OPEN, 1);

		PlayerLoadoutSnapshot readySnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.bankOpen(false)
			.activeSpellbook(SpellbookType.ANCIENT)
			.prayerPercent(95)
			.runEnergyPercent(95)
			.specEnergyPercent(100)
			.skillLevels(skills)
			.inventoryCounts(invReady)
			.equipmentCounts(Collections.singletonMap(ItemID.SW_SLAYER_HELM_I_HYDRA, 1))
			.runePouchCounts(Collections.singletonMap(ItemID.DEATHRUNE, 300))
			.bankCounts(bank)
			.build();

		ChecklistEvaluation readyEval = ChecklistEvaluator.evaluate(checklist, readySnap, true);
		assertTrue(readyEval.isReady());
		assertEquals(ItemStatus.SATISFIED, readyEval.getItems().get(4).getStatus());
	}

	@Test
	public void recognizesForestryTwoHandedAxesAndWornForestryKit()
	{
		TripChecklist wcPreset = BuiltInPresets.all().stream()
			.filter(p -> "preset-skilling-woodcutting".equals(p.getId()))
			.findFirst()
			.orElseThrow();

		Map<Integer, Integer> worn = new HashMap<>();
		worn.put(ItemID.DRAGON_AXE_2H, 1);
		worn.put(ItemID.FORESTRY_BASKET_OPEN, 1);
		worn.put(ItemID.FORESTRY_LUMBERJACK_HAT, 1);
		worn.put(ItemID.FORESTRY_LUMBERJACK_TOP, 1);
		worn.put(ItemID.FORESTRY_LUMBERJACK_LEGS, 1);
		worn.put(ItemID.FORESTRY_LUMBERJACK_BOOTS, 1);

		Map<Integer, Integer> inv = new HashMap<>();
		inv.put(ItemID.KNIFE, 1);
		inv.put(ItemID.TINDERBOX, 1);

		PlayerLoadoutSnapshot choppingSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 65))
			.equipmentCounts(worn)
			.inventoryCounts(inv)
			.build();

		ChecklistEvaluation eval = ChecklistEvaluator.evaluate(wcPreset, choppingSnap, true);
		assertTrue("Worn Dragon 2h axe should satisfy Woodcutting / Forestry Trip", eval.isReady());
		assertEquals(ItemID.DRAGON_AXE_2H, eval.getItems().get(0).getRecommendedItemId());
		assertEquals("4/4 Forestry outfit pieces must satisfy Lumberjack / Forestry Outfit",
			ItemStatus.SATISFIED, eval.getItems().get(1).getStatus());
		assertEquals(ItemStatus.SATISFIED, eval.getItems().get(2).getStatus());
		assertEquals("Worn Forestry Basket must also satisfy Log / Forestry Basket",
			ItemStatus.SATISFIED, eval.getItems().get(3).getStatus());
		assertEquals("Knife satisfied", ItemStatus.SATISFIED, eval.getItems().get(4).getStatus());
		assertEquals("Tinderbox satisfied", ItemStatus.SATISFIED, eval.getItems().get(5).getStatus());

		// Plain Forestry Kit without Log Basket or Forestry Basket: kit is satisfied, Log Basket falls back to base Log Basket (not Forestry Basket)
		Map<Integer, Integer> plainKitWorn = new HashMap<>();
		plainKitWorn.put(ItemID.RUNE_AXE_2H, 1);
		plainKitWorn.put(ItemID.FORESTRY_KIT, 1);
		plainKitWorn.put(ItemID.RAMBLE_LUMBERJACK_HAT, 1);

		Map<Integer, Integer> partialOutfitBank = new HashMap<>();
		partialOutfitBank.put(ItemID.RAMBLE_LUMBERJACK_HAT, 1);
		partialOutfitBank.put(ItemID.RAMBLE_LUMBERJACK_TOP, 1);
		partialOutfitBank.put(ItemID.RAMBLE_LUMBERJACK_LEGS, 1);

		PlayerLoadoutSnapshot plainKitSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 55))
			.equipmentCounts(plainKitWorn)
			.inventoryCounts(Collections.emptyMap())
			.bankCounts(partialOutfitBank)
			.build();

		ChecklistEvaluation plainEval = ChecklistEvaluator.evaluate(wcPreset, plainKitSnap, true);
		assertTrue("Worn Rune 2h axe + plain Forestry Kit should be READY", plainEval.isReady());
		assertEquals("Already-worn Lumberjack hat in bank must not be highlighted",
			null, plainEval.getBankHighlight(ItemID.RAMBLE_LUMBERJACK_HAT));
		assertNotNull("Unworn Lumberjack top in bank should be highlighted",
			plainEval.getBankHighlight(ItemID.RAMBLE_LUMBERJACK_TOP));
		assertEquals(ItemID.FORESTRY_KIT, plainEval.getItems().get(2).getRecommendedItemId());
		assertEquals(ItemStatus.SATISFIED, plainEval.getItems().get(2).getStatus());
		assertEquals(ItemStatus.OPTIONAL_MISSING, plainEval.getItems().get(3).getStatus());
		assertEquals("Unowned combined Forestry Basket must not be pushed over base Log Basket",
			ItemID.LOG_BASKET_OPEN, plainEval.getItems().get(3).getRecommendedItemId());

		// Worn Fish Sack Barrel + Angler outfit satisfies Fishing preset
		TripChecklist fishPreset = BuiltInPresets.all().stream()
			.filter(p -> "preset-skilling-fishing".equals(p.getId()))
			.findFirst()
			.orElseThrow();
		Map<Integer, Integer> fishWorn = new HashMap<>();
		fishWorn.put(ItemID.DRAGON_HARPOON, 1);
		fishWorn.put(ItemID.FISH_SACK_BARREL_OPEN, 1);
		PlayerLoadoutSnapshot fishSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.FISHING, 70))
			.equipmentCounts(fishWorn)
			.build();
		ChecklistEvaluation fishEval = ChecklistEvaluator.evaluate(fishPreset, fishSnap, true);
		assertTrue(fishEval.isReady());
		assertEquals(ItemStatus.SATISFIED, fishEval.getItems().get(2).getStatus());
		assertEquals(ItemID.FISH_SACK_BARREL_OPEN, fishEval.getItems().get(2).getRecommendedItemId());

		// Daeyalt Essence satisfies Runecrafting preset
		TripChecklist rcPreset = BuiltInPresets.all().stream()
			.filter(p -> "preset-skilling-runecraft".equals(p.getId()))
			.findFirst()
			.orElseThrow();
		Map<Integer, Integer> rcInv = new HashMap<>();
		rcInv.put(ItemID.RCU_POUCH_COLOSSAL, 1);
		rcInv.put(ItemID.BLANKRUNE_DAEYALT, 25);
		PlayerLoadoutSnapshot rcSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.runEnergyPercent(90)
			.skillLevels(Collections.singletonMap(Skill.RUNECRAFT, 90))
			.inventoryCounts(rcInv)
			.build();
		assertTrue("Colossal pouch + 25 Daeyalt essence should satisfy Runecrafting Trip",
			ChecklistEvaluator.evaluate(rcPreset, rcSnap, true).isReady());
	}

	@Test
	public void accountAwareBisSelectsAndHighlightsOnlyBestUsableOwnedTier()
	{
		TripChecklist combatChecklist = TripChecklist.builder()
			.id("custom-bis-test")
			.name("BiS Selection Test")
			.category(ChecklistCategory.BOSSING)
			.items(Arrays.asList(
				ChecklistItem.group("Axe", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Melee Weapon", ItemGroup.MELEE_WEAPON, 1, ItemSlotScope.EQUIPMENT, false)
			))
			.build();

		// P2P account with 65 WC, 70 Attack; bank contains unusable Crystal/Scythe + usable Dragon 2h / Whip + junk Bronze / Rune Scim
		Map<Skill, Integer> midP2pSkills = new EnumMap<>(Skill.class);
		midP2pSkills.put(Skill.WOODCUTTING, 65);
		midP2pSkills.put(Skill.ATTACK, 70);
		midP2pSkills.put(Skill.STRENGTH, 70);

		Map<Integer, Integer> richBank = new HashMap<>();
		richBank.put(ItemID.CRYSTAL_AXE_2H, 1);
		richBank.put(ItemID.DRAGON_AXE_2H, 1);
		richBank.put(ItemID.BRONZE_AXE, 1);
		richBank.put(ItemID.SCYTHE_OF_VITUR, 1);
		richBank.put(ItemID.ABYSSAL_WHIP, 1);
		richBank.put(ItemID.RUNE_SCIMITAR, 1);

		PlayerLoadoutSnapshot midP2pSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.bankOpen(true)
			.skillLevels(midP2pSkills)
			.bankCounts(richBank)
			.build();

		ChecklistEvaluation p2pEval = ChecklistEvaluator.evaluate(combatChecklist, midP2pSnap, true);
		ItemEvaluation axeEval = p2pEval.getItems().get(0);
		ItemEvaluation wepEval = p2pEval.getItems().get(1);

		assertEquals(ItemID.DRAGON_AXE_2H, axeEval.getRecommendedItemId());
		assertTrue(axeEval.isRecommendedFromBank());
		assertEquals(ItemID.ABYSSAL_WHIP, wepEval.getRecommendedItemId());
		assertTrue(wepEval.isRecommendedFromBank());

		// Bank highlights must target ONLY Dragon 2h Axe & Abyssal Whip (not unusable Crystal/Scythe or junk Bronze/Rune)
		assertNotNull(p2pEval.getBankHighlight(ItemID.DRAGON_AXE_2H));
		assertNull(p2pEval.getBankHighlight(ItemID.CRYSTAL_AXE_2H));
		assertNull(p2pEval.getBankHighlight(ItemID.BRONZE_AXE));
		assertNotNull(p2pEval.getBankHighlight(ItemID.ABYSSAL_WHIP));
		assertNull(p2pEval.getBankHighlight(ItemID.SCYTHE_OF_VITUR));
		assertNull(p2pEval.getBankHighlight(ItemID.RUNE_SCIMITAR));

		// F2P world with 50 WC, 50 Attack -> must pick F2P Rune Axe (theoretical) and Rune Scimitar (from bank), never P2P items
		Map<Skill, Integer> f2pSkills = new EnumMap<>(Skill.class);
		f2pSkills.put(Skill.WOODCUTTING, 50);
		f2pSkills.put(Skill.ATTACK, 50);

		PlayerLoadoutSnapshot f2pSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(false)
			.bankOpen(true)
			.skillLevels(f2pSkills)
			.bankCounts(richBank)
			.build();

		ChecklistEvaluation f2pEval = ChecklistEvaluator.evaluate(combatChecklist, f2pSnap, true);
		assertEquals("F2P bank has only Bronze axe usable -> pick Bronze axe from bank",
			ItemID.BRONZE_AXE, f2pEval.getItems().get(0).getRecommendedItemId());
		assertEquals("F2P bank has Rune scimitar usable -> pick Rune scimitar over P2P Whip",
			ItemID.RUNE_SCIMITAR, f2pEval.getItems().get(1).getRecommendedItemId());
		assertNotNull(f2pEval.getBankHighlight(ItemID.RUNE_SCIMITAR));
		assertNull(f2pEval.getBankHighlight(ItemID.ABYSSAL_WHIP));
	}

	@Test
	public void decodesSpellbookAndIronmanVarbitsCleanly()
	{
		assertEquals(SpellbookType.STANDARD, SpellbookType.fromVarbit(0));
		assertEquals(SpellbookType.ANCIENT, SpellbookType.fromVarbit(1));
		assertEquals(SpellbookType.LUNAR, SpellbookType.fromVarbit(2));
		assertEquals(SpellbookType.ARCEUUS, SpellbookType.fromVarbit(3));

		assertEquals(PlayerLoadoutSnapshot.IronmanType.NORMAL, PlayerLoadoutSnapshot.decodeAccountType(0));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(1));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.ULTIMATE_IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(2));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.HARDCORE_IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(3));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.GROUP_IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(4));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.HARDCORE_GROUP_IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(5));
		assertEquals(PlayerLoadoutSnapshot.IronmanType.GROUP_IRONMAN, PlayerLoadoutSnapshot.decodeAccountType(6));
	}

	@Test
	public void captureLoadoutMapsSmartGroupsAndRunePouchRunes()
	{
		Map<Integer, Integer> worn = Collections.singletonMap(ItemID.SLAYER_HELM_I, 1);
		Map<Integer, Integer> inv = new HashMap<>();
		inv.put(ItemID._4DOSEPRAYERRESTORE, 2);
		inv.put(ItemID._3DOSEPRAYERRESTORE, 1);
		inv.put(ItemID.SPADE, 1);
		inv.put(ItemID.DIVINE_RUNE_POUCH, 1);

		PlayerLoadoutSnapshot snap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.activeSpellbook(SpellbookType.LUNAR)
			.equipmentCounts(worn)
			.inventoryCounts(inv)
			.runePouchCounts(Collections.singletonMap(ItemID.ASTRALRUNE, 250))
			.build();

		TripChecklist captured = LoadoutCapture.capture("Lunar Slayer", ChecklistCategory.SLAYER, snap, true, id -> "Item " + id);
		assertFalse(captured.isBuiltIn());
		assertEquals(SpellbookType.LUNAR, captured.getRequiredSpellbook());
		assertTrue("Captured checklist must immediately evaluate as READY against same snapshot",
			ChecklistEvaluator.evaluate(captured, snap, true).isReady());

		boolean foundGroupedPrayer = captured.getItems().stream()
			.anyMatch(i -> ItemGroup.PRAYER_POTION.name().equals(i.getGroupId()) && i.getQuantity() == 3);
		assertTrue("Expected 4-dose and 3-dose prayer potions to collapse into qty 3 PRAYER_POTION group", foundGroupedPrayer);

		boolean foundPouchAstrals = captured.getItems().stream()
			.anyMatch(i -> i.getItemId() == ItemID.ASTRALRUNE && i.getQuantity() == 250 && i.isCheckRunePouch());
		assertTrue("Expected Rune Pouch astral runes to be captured with checkRunePouch=true", foundPouchAstrals);
	}

	@Test
	public void enforcesMinFreeSlotsAndRangedAmmoSlotCheck()
	{
		TripChecklist wcPreset = BuiltInPresets.all().stream()
			.filter(p -> "preset-skilling-woodcutting".equals(p.getId()))
			.findFirst()
			.orElseThrow();

		PlayerLoadoutSnapshot crowdedSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.freeInventorySlots(6)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 75))
			.equipmentCounts(Collections.singletonMap(ItemID.DRAGON_AXE, 1))
			.build();

		ChecklistEvaluation crowdedEval = ChecklistEvaluator.evaluate(wcPreset, crowdedSnap, true);
		assertFalse("Fewer free slots than minFreeSlots must block READY", crowdedEval.isReady());
		assertTrue(crowdedEval.getConditions().stream()
			.anyMatch(c -> "Free Inv Slots".equals(c.getLabel()) && !c.isSatisfied()));

		PlayerLoadoutSnapshot spaciousSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.freeInventorySlots(20)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 75))
			.equipmentCounts(Collections.singletonMap(ItemID.DRAGON_AXE, 1))
			.build();
		assertTrue(ChecklistEvaluator.evaluate(wcPreset, spaciousSnap, true).isReady());

		TripChecklist rangedCheck = TripChecklist.builder()
			.id("custom-ammo-test")
			.name("Ranged Ammo Check")
			.category(ChecklistCategory.BOSSING)
			.checkRangedAmmo(true)
			.items(Collections.singletonList(
				ChecklistItem.group("Ranged Weapon", ItemGroup.RANGED_WEAPON, 1, ItemSlotScope.EQUIPMENT, false)
			))
			.build();

		PlayerLoadoutSnapshot tbowNoArrows = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.equippedWeaponId(ItemID.TWISTED_BOW)
			.equippedAmmoId(-1)
			.equipmentCounts(Collections.singletonMap(ItemID.TWISTED_BOW, 1))
			.build();
		ChecklistEvaluation noAmmoEval = ChecklistEvaluator.evaluate(rangedCheck, tbowNoArrows, true);
		assertFalse("Twisted bow with empty ammo slot must fail Ammo Slot check", noAmmoEval.isReady());
		assertTrue(noAmmoEval.getConditions().stream()
			.anyMatch(c -> "Ammo Slot".equals(c.getLabel()) && !c.isSatisfied()));

		PlayerLoadoutSnapshot tbowWithArrows = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.equippedWeaponId(ItemID.TWISTED_BOW)
			.equippedAmmoId(ItemID.DRAGON_ARROW)
			.equipmentCounts(Collections.singletonMap(ItemID.TWISTED_BOW, 1))
			.build();
		assertTrue("Twisted bow with equipped arrows must pass Ammo Slot check",
			ChecklistEvaluator.evaluate(rangedCheck, tbowWithArrows, true).isReady());

		PlayerLoadoutSnapshot bowfaSelfContained = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.equippedWeaponId(ItemID.BOW_OF_FAERDHINEN_INFINITE)
			.equippedAmmoId(-1)
			.equipmentCounts(Collections.singletonMap(ItemID.BOW_OF_FAERDHINEN_INFINITE, 1))
			.build();
		ChecklistEvaluation bowfaEval = ChecklistEvaluator.evaluate(rangedCheck, bowfaSelfContained, true);
		assertTrue("Bow of faerdhinen should pass Ammo Slot check as self-contained", bowfaEval.isReady());
		assertTrue(bowfaEval.getConditions().stream()
			.anyMatch(c -> "Ammo Slot".equals(c.getLabel()) && c.isSatisfied() && "Self-contained".equals(c.getCurrentValue())));
	}

	@Test
	public void detectsCarriedEmptyOrUnchargedItemsWithoutFlaggingBankedItems()
	{
		TripChecklist clueChecklist = TripChecklist.builder()
			.id("custom-charge-test")
			.name("Charge Warning Test")
			.category(ChecklistCategory.CLUES)
			.items(Arrays.asList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Amulet of Glory", ItemGroup.AMULET_OF_GLORY, 1, ItemSlotScope.ANY, true)
			))
			.build();

		Map<Integer, Integer> inv = new HashMap<>();
		inv.put(ItemID.SPADE, 1);
		inv.put(ItemID.ECTOPHIAL_EMPTY, 1);
		inv.put(ItemID.BOTTOMLESS_COMPOST_BUCKET, 1);
		inv.put(ItemID.AMULET_OF_GLORY, 1);

		PlayerLoadoutSnapshot unchargedSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.inventoryCounts(inv)
			.equipmentCounts(Collections.singletonMap(ItemID.DRAGONFIRE_SHIELD_UNCHARGED, 1))
			.build();

		ChecklistEvaluation warnEval = ChecklistEvaluator.evaluate(clueChecklist, unchargedSnap, true);
		assertFalse("Carried empty/uncharged items must block READY", warnEval.isReady());
		long warningCount = warnEval.getConditions().stream()
			.filter(c -> "Charge Warning".equals(c.getLabel()) && !c.isSatisfied())
			.count();
		assertEquals("Expected 4 charge warnings (Ectophial, Bottomless bucket, DFS, uncharged Glory)", 4, warningCount);

		// Uncharged items in bank only + uncharged Glory on a checklist that does not request Glory -> READY
		TripChecklist plainChecklist = TripChecklist.builder()
			.id("custom-plain")
			.name("Plain Spade")
			.category(ChecklistCategory.CUSTOM)
			.items(Collections.singletonList(
				ChecklistItem.exact("Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false)
			))
			.build();

		Map<Integer, Integer> cleanInv = new HashMap<>();
		cleanInv.put(ItemID.SPADE, 1);
		cleanInv.put(ItemID.AMULET_OF_GLORY, 1);

		Map<Integer, Integer> unchargedInBank = new HashMap<>();
		unchargedInBank.put(ItemID.ECTOPHIAL_EMPTY, 1);
		unchargedInBank.put(ItemID.DRAGONFIRE_SHIELD_UNCHARGED, 1);

		PlayerLoadoutSnapshot bankOnlySnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.inventoryCounts(cleanInv)
			.bankCounts(unchargedInBank)
			.build();

		ChecklistEvaluation cleanEval = ChecklistEvaluator.evaluate(plainChecklist, bankOnlySnap, true);
		assertTrue("Banked uncharged items and unrelated uncharged Glory must not trigger warnings", cleanEval.isReady());
		for (ConditionCheck cond : cleanEval.getConditions())
		{
			assertFalse("No Charge Warning expected", "Charge Warning".equals(cond.getLabel()));
		}
	}

	@Test
	public void requiresManualRemindersAndSortsMissingItemsFirst()
	{
		TripChecklist wtPreset = BuiltInPresets.all().stream()
			.filter(p -> "preset-minigame-wintertodt".equals(p.getId()))
			.findFirst()
			.orElseThrow();

		Map<Integer, Integer> wtInv = new HashMap<>();
		wtInv.put(ItemID.KNIFE, 1);
		wtInv.put(ItemID.HAMMER, 1);
		wtInv.put(ItemID.TINDERBOX, 1);
		wtInv.put(ItemID.JUG_WINE, 6);

		PlayerLoadoutSnapshot wtSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.freeInventorySlots(18)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 70))
			.equipmentCounts(Collections.singletonMap(ItemID.DRAGON_AXE, 1))
			.inventoryCounts(wtInv)
			.build();

		ChecklistEvaluation uncheckedEval = ChecklistEvaluator.evaluate(wtPreset, wtSnap, true, Collections.emptySet());
		assertFalse("Unchecked manual reminder must block READY", uncheckedEval.isReady());
		assertEquals(0, uncheckedEval.getRemindersChecked());
		assertEquals(1, uncheckedEval.getRemindersTotal());

		ChecklistEvaluation checkedEval = ChecklistEvaluator.evaluate(
			wtPreset,
			wtSnap,
			true,
			Collections.singleton("Wearing 4 pieces of warm clothing")
		);
		assertTrue("Checking the Wintertodt warm clothing reminder must make checklist READY", checkedEval.isReady());
		assertEquals(1, checkedEval.getRemindersChecked());

		// Verify missing-first sort ordering: MISSING -> PARTIAL -> OPTIONAL_MISSING (bank) -> OPTIONAL_MISSING -> SATISFIED
		TripChecklist sortList = TripChecklist.builder()
			.id("custom-sort")
			.name("Sort Order")
			.category(ChecklistCategory.CUSTOM)
			.items(Arrays.asList(
				ChecklistItem.exact("Satisfied Spade", ItemID.SPADE, 1, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Optional No Bank", ItemID.RAKE, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Optional In Bank", ItemID.CHISEL, 1, ItemSlotScope.INVENTORY, true),
				ChecklistItem.exact("Partial Food", ItemID.SHARK, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.exact("Missing Rope", ItemID.ROPE, 1, ItemSlotScope.INVENTORY, false)
			))
			.build();

		Map<Integer, Integer> sortInv = new HashMap<>();
		sortInv.put(ItemID.SPADE, 1);
		sortInv.put(ItemID.SHARK, 2);

		PlayerLoadoutSnapshot sortSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.inventoryCounts(sortInv)
			.bankCounts(Collections.singletonMap(ItemID.CHISEL, 1))
			.build();

		List<ItemEvaluation> sorted = ChecklistEvaluator.evaluate(sortList, sortSnap, true).getItemsSortedMissingFirst();
		assertEquals("Missing Rope", sorted.get(0).getItem().getLabel());
		assertEquals("Partial Food", sorted.get(1).getItem().getLabel());
		assertEquals("Optional In Bank", sorted.get(2).getItem().getLabel());
		assertEquals("Optional No Bank", sorted.get(3).getItem().getLabel());
		assertEquals("Satisfied Spade", sorted.get(4).getItem().getLabel());
	}

	@Test
	public void encodesAndDecodesPerAccountBankCacheSafely()
	{
		Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID.ABYSSAL_WHIP, 1);
		bank.put(ItemID.SHARK, 450);
		bank.put(ItemID.DRAGON_AXE, 0);
		bank.put(-5, 10);

		String encoded = TripChecklistPlugin.encodeBankCounts(bank);
		Map<Integer, Integer> decoded = TripChecklistPlugin.decodeBankCounts(encoded);
		assertEquals(2, decoded.size());
		assertEquals(Integer.valueOf(1), decoded.get(ItemID.ABYSSAL_WHIP));
		assertEquals(Integer.valueOf(450), decoded.get(ItemID.SHARK));

		Map<Integer, Integer> resilient = TripChecklistPlugin.decodeBankCounts("bad,12:nope,:5,4151:3,995:-2");
		assertEquals(1, resilient.size());
		assertEquals(Integer.valueOf(3), resilient.get(4151));
		assertTrue(TripChecklistPlugin.decodeBankCounts("").isEmpty());
		assertTrue(TripChecklistPlugin.decodeBankCounts(null).isEmpty());
	}

	@Test
	public void autoCompleteBehaviorMatchesBankCloseAndImmediateTransitions()
	{
		// Default mode: closes ONLY on bank open -> closed while READY
		assertTrue(TripChecklistPlugin.shouldAutoComplete(
			TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE, true, false, true, true));
		assertFalse("Stay open while bank is still open so player can grab optional items",
			TripChecklistPlugin.shouldAutoComplete(
				TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE, true, true, false, true));
		assertFalse("Stay open when becoming READY outside bank",
			TripChecklistPlugin.shouldAutoComplete(
				TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE, false, false, false, true));
		assertFalse("Never close when not READY",
			TripChecklistPlugin.shouldAutoComplete(
				TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE, true, false, false, false));

		// Manual mode: never auto-closes
		assertFalse(TripChecklistPlugin.shouldAutoComplete(
			TripChecklistConfig.OnReadyBehavior.MANUAL_ONLY, true, false, false, true));

		// Immediate mode: closes on not-ready -> ready transition, not when opening an already-ready checklist
		assertTrue(TripChecklistPlugin.shouldAutoComplete(
			TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_IMMEDIATELY, true, true, false, true));
		assertFalse(TripChecklistPlugin.shouldAutoComplete(
			TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_IMMEDIATELY, false, false, true, true));
	}

	@Test
	public void coversNotedItemsBlessingsPartialBisOutfitsUnlimitedBadgesAndUpdatedSkillGates()
	{
		// 1. Noted inventory helper skips INV only
		assertTrue(PlayerLoadoutSnapshot.isNotedItem(true, ItemID.SHARK));
		assertFalse(PlayerLoadoutSnapshot.isNotedItem(true, -1));
		assertFalse(PlayerLoadoutSnapshot.isNotedItem(false, ItemID.SHARK));

		// 2. Blessings do NOT satisfy Ranged Ammo Slot; expanded self-contained weapons DO
		TripChecklist ammoCheck = TripChecklist.builder()
			.id("custom-ammo-check")
			.name("Ammo Slot Check")
			.category(ChecklistCategory.BOSSING)
			.checkRangedAmmo(true)
			.build();

		PlayerLoadoutSnapshot tbowWithBlessing = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.equippedWeaponId(ItemID.TWISTED_BOW)
			.equippedAmmoId(ItemID.ZEAH_BLESSING_ELITE)
			.build();
		assertFalse("Rada's Blessing must not satisfy Ranged Ammo Slot",
			ChecklistEvaluator.evaluate(ammoCheck, tbowWithBlessing, true).isReady());

		PlayerLoadoutSnapshot chinsSelfContained = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.equippedWeaponId(ItemID.CHINCHOMPA_BLACK)
			.equippedAmmoId(-1)
			.build();
		assertTrue("Self-contained ranged weapon must pass Ammo Slot check",
			ChecklistEvaluator.evaluate(ammoCheck, chinsSelfContained, true).isReady());

		// 3. Ornamented unloaded blowpipe warns; inactive crystal pickaxe / empty infernal axe do NOT trigger false warnings
		TripChecklist miningChecklist = TripChecklist.builder()
			.id("custom-mining")
			.name("Mining Check")
			.category(ChecklistCategory.SKILLING)
			.items(Collections.singletonList(
				ChecklistItem.group("Pickaxe", ItemGroup.PICKAXE, 1, ItemSlotScope.ANY, false)
			))
			.build();

		PlayerLoadoutSnapshot inactivePickSnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.MINING, 75))
			.equipmentCounts(Collections.singletonMap(ItemID.CRYSTAL_PICKAXE_INACTIVE, 1))
			.inventoryCounts(Collections.singletonMap(ItemID.INFERNAL_AXE_EMPTY, 1))
			.build();
		assertTrue("Inactive crystal/empty infernal tools still function and should not warn",
			ChecklistEvaluator.evaluate(miningChecklist, inactivePickSnap, true).isReady());

		assertFalse(UnchargedItemDetector.detectCarriedWarnings(
			ammoCheck,
			PlayerLoadoutSnapshot.builder()
				.loggedIn(true)
				.equipmentCounts(Collections.singletonMap(ItemID.TOXIC_BLOWPIPE_ORNAMENT, 1))
				.build()
		).isEmpty());

		// 4. PARTIAL bank BiS recommendation, ANY tier comparison, duplicate outfit pieces, unlimited -1 badge
		Map<Skill, Integer> skills = new EnumMap<>(Skill.class);
		skills.put(Skill.WOODCUTTING, 65);
		TripChecklist advChecklist = TripChecklist.builder()
			.id("custom-adv")
			.name("Advanced Highlight Check")
			.category(ChecklistCategory.SLAYER)
			.items(Arrays.asList(
				ChecklistItem.group("Prayer Potions", ItemGroup.PRAYER_POTION, 4, ItemSlotScope.INVENTORY, false),
				ChecklistItem.group("Axe", ItemGroup.AXE, 1, ItemSlotScope.ANY, false),
				ChecklistItem.group("Lumberjack Outfit", ItemGroup.LUMBERJACK_OUTFIT, 4, ItemSlotScope.EQUIPMENT, false),
				ChecklistItem.group("Compost", ItemGroup.COMPOST, 8, ItemSlotScope.INVENTORY, false)
			))
			.build();

		Map<Integer, Integer> inv = new HashMap<>();
		inv.put(ItemID._3DOSEPRAYERRESTORE, 1);
		inv.put(ItemID.DRAGON_AXE, 1);

		Map<Integer, Integer> worn = new HashMap<>();
		worn.put(ItemID.BRONZE_AXE, 1);
		worn.put(ItemID.FORESTRY_LUMBERJACK_HAT, 1);

		Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID._4DOSE2RESTORE, 25);
		bank.put(ItemID.FORESTRY_LUMBERJACK_TOP, 3); // 3 duplicate tops in bank must only count as 1 distinct outfit piece
		bank.put(ItemID.FORESTRY_LUMBERJACK_LEGS, 1);
		bank.put(ItemID.FORESTRY_LUMBERJACK_BOOTS, 1);
		bank.put(ItemID.BOTTOMLESS_COMPOST_BUCKET_FILLED, 1);

		PlayerLoadoutSnapshot snap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(skills)
			.inventoryCounts(inv)
			.equipmentCounts(worn)
			.bankCounts(bank)
			.build();

		ChecklistEvaluation eval = ChecklistEvaluator.evaluate(advChecklist, snap, true);
		assertEquals("PARTIAL item must recommend higher BiS potion from bank",
			ItemID._4DOSE2RESTORE, eval.getItems().get(0).getRecommendedItemId());
		assertTrue(eval.getItems().get(0).isRecommendedFromBank());
		assertEquals("ANY scope must pick carried Dragon Axe over worn Bronze Axe",
			ItemID.DRAGON_AXE, eval.getItems().get(1).getRecommendedItemId());
		assertNotNull("Duplicate bank tops must not prevent highlighting legs & boots",
			eval.getBankHighlight(ItemID.FORESTRY_LUMBERJACK_BOOTS));
		assertNotNull(eval.getBankHighlight(ItemID.FORESTRY_LUMBERJACK_LEGS));
		assertEquals("Unlimited variant badge must show -1, not full required qty",
			1, eval.getBankHighlight(ItemID.BOTTOMLESS_COMPOST_BUCKET_FILLED).getMissingCount());

		// 5. Updated skill gates & Kodai/Mist water rune source
		PlayerLoadoutSnapshot lowHp = PlayerLoadoutSnapshot.builder()
			.loggedIn(true).membersWorld(true)
			.skillLevels(Map.of(Skill.HITPOINTS, 85, Skill.ATTACK, 75, Skill.RANGED, 74, Skill.RUNECRAFT, 25,
				Skill.DEFENCE, 80, Skill.STRENGTH, 79, Skill.MAGIC, 80, Skill.AGILITY, 45))
			.build();
		assertFalse("Rancour requires 90 HP", ItemGroup.MELEE_AMULET.isUsableBy(ItemID.AMULET_OF_RANCOUR, lowHp));
		assertFalse("Emberlight requires 77 Attack", ItemGroup.MELEE_WEAPON.isUsableBy(ItemID.EMBERLIGHT, lowHp));
		assertFalse("Scorching bow requires 77 Ranged", ItemGroup.RANGED_WEAPON.isUsableBy(ItemID.SCORCHING_BOW, lowHp));
		assertTrue("Colossal pouch usable at 25 Runecraft", ItemGroup.ESSENCE_POUCH.isUsableBy(ItemID.RCU_POUCH_COLOSSAL, lowHp));
		assertFalse("Avernic treads require 80 in all 4 combat stats", ItemGroup.MELEE_BOOTS.isUsableBy(ItemID.AVERNIC_TREADS, lowHp));
		assertFalse("Recolored crystal helm requires 50 Agility", ItemGroup.RANGED_HEAD.isUsableBy(ItemID.CRYSTAL_HELMET_HEFIN, lowHp));
		assertTrue("Kodai wand satisfies Burst/Barrage water rune source",
			ItemGroup.WATER_RUNE_SOURCE.satisfiesFullQuantity(ItemID.KODAI_WAND));
	}
}
