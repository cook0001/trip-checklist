package com.tripchecklist;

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
import com.tripchecklist.logic.ChecklistEvaluator.ItemStatus;
import com.tripchecklist.logic.LoadoutCapture;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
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
				ChecklistItem.exact("Herb Sack", ItemID.SLAYER_HERB_SACK, 1, ItemSlotScope.INVENTORY, true)
			))
			.build();

		// Slayer helm in inventory (wrong slot), partial prayer pots, wrong spellbook -> NOT ready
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
			.bankOpen(true)
			.activeSpellbook(SpellbookType.STANDARD)
			.prayerPercent(85)
			.runEnergyPercent(95)
			.specEnergyPercent(100)
			.inventoryCounts(invPartial)
			.equipmentCounts(Collections.emptyMap())
			.runePouchCounts(Collections.singletonMap(ItemID.DEATHRUNE, 300))
			.bankCounts(bank)
			.build();

		ChecklistEvaluation eval = ChecklistEvaluator.evaluate(checklist, notReadySnap);
		assertFalse(eval.isReady());
		assertEquals(ItemStatus.MISSING, eval.getItems().get(0).getStatus());
		assertEquals(ItemStatus.PARTIAL, eval.getItems().get(1).getStatus());
		assertEquals(2, eval.getItems().get(1).getMissingCount());
		assertEquals(50, eval.getItems().get(1).getInBankCount());
		assertEquals(ItemStatus.SATISFIED, eval.getItems().get(2).getStatus());
		assertTrue("Bottomless compost bucket should satisfy full qty 8", eval.getItems().get(2).isSatisfiedByUnlimitedVariant());
		assertEquals("200 inv + 300 rune pouch death runes satisfy 500", ItemStatus.SATISFIED, eval.getItems().get(3).getStatus());
		assertEquals(ItemStatus.OPTIONAL_MISSING, eval.getItems().get(4).getStatus());

		// Bank highlights must include all variants in PRAYER_POTION with missingCount=2, and exclude satisfied items
		BankHighlightHint restoreHint = eval.getBankHighlight(ItemID._4DOSE2RESTORE);
		assertNotNull(restoreHint);
		assertEquals(2, restoreHint.getMissingCount());
		assertFalse(restoreHint.isOptional());
		assertNull("Satisfied Death Runes must not be highlighted in bank", eval.getBankHighlight(ItemID.DEATHRUNE));
		assertNull("Satisfied Compost must not be highlighted in bank", eval.getBankHighlight(ItemID.BUCKET_ULTRACOMPOST));

		// Now equip Slayer Helm, carry 2 more Super Restores, switch to Ancient, top up prayer -> READY (even without optional Herb Sack)
		Map<Integer, Integer> invReady = new HashMap<>(invPartial);
		invReady.remove(ItemID.SLAYER_HELM_I);
		invReady.put(ItemID._4DOSE2RESTORE, 2);

		PlayerLoadoutSnapshot readySnap = PlayerLoadoutSnapshot.builder()
			.loggedIn(true)
			.bankOpen(false)
			.activeSpellbook(SpellbookType.ANCIENT)
			.prayerPercent(95)
			.runEnergyPercent(95)
			.specEnergyPercent(100)
			.inventoryCounts(invReady)
			.equipmentCounts(Collections.singletonMap(ItemID.SLAYER_HELM_I_HYDRA, 1))
			.runePouchCounts(Collections.singletonMap(ItemID.DEATHRUNE, 300))
			.bankCounts(bank)
			.build();

		ChecklistEvaluation readyEval = ChecklistEvaluator.evaluate(checklist, readySnap);
		assertTrue("All required items and conditions met; missing optional Herb Sack must not block Ready", readyEval.isReady());
		assertEquals(4, readyEval.getRequiredSatisfied());
		assertEquals(4, readyEval.getRequiredTotal());
		assertEquals(4, readyEval.getConditionsSatisfied());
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
			.activeSpellbook(SpellbookType.LUNAR)
			.equipmentCounts(worn)
			.inventoryCounts(inv)
			.runePouchCounts(Collections.singletonMap(ItemID.ASTRALRUNE, 250))
			.build();

		TripChecklist captured = LoadoutCapture.capture("Lunar Slayer", ChecklistCategory.SLAYER, snap, true, id -> "Item " + id);
		assertFalse(captured.isBuiltIn());
		assertEquals(SpellbookType.LUNAR, captured.getRequiredSpellbook());
		assertTrue("Captured checklist must immediately evaluate as READY against same snapshot",
			ChecklistEvaluator.evaluate(captured, snap).isReady());

		boolean foundGroupedPrayer = captured.getItems().stream()
			.anyMatch(i -> ItemGroup.PRAYER_POTION.name().equals(i.getGroupId()) && i.getQuantity() == 3);
		assertTrue("Expected 4-dose and 3-dose prayer potions to collapse into qty 3 PRAYER_POTION group", foundGroupedPrayer);

		boolean foundPouchAstrals = captured.getItems().stream()
			.anyMatch(i -> i.getItemId() == ItemID.ASTRALRUNE && i.getQuantity() == 250 && i.isCheckRunePouch());
		assertTrue("Expected Rune Pouch astral runes to be captured with checkRunePouch=true", foundPouchAstrals);
	}
}
