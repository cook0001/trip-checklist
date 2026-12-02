package com.tripchecklist.logic;

import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Value;

public final class ChecklistEvaluator
{
	public enum ItemStatus
	{
		SATISFIED,
		PARTIAL,
		MISSING,
		OPTIONAL_MISSING
	}

	@Value
	public static class ItemEvaluation
	{
		ChecklistItem item;
		ItemStatus status;
		int ownedCount;
		int requiredCount;
		int inBankCount;
		boolean satisfiedByUnlimitedVariant;
		int recommendedItemId;
		boolean recommendedFromBank;

		public int getMissingCount()
		{
			return Math.max(0, requiredCount - ownedCount);
		}

		public boolean isSatisfied()
		{
			return status == ItemStatus.SATISFIED;
		}
	}

	@Value
	public static class ConditionCheck
	{
		String label;
		String currentValue;
		String expectedValue;
		boolean satisfied;
	}

	@Value
	public static class ReminderCheck
	{
		String text;
		boolean checked;
	}

	@Value
	public static class BankHighlightHint
	{
		String label;
		int missingCount;
		boolean optional;
	}

	@Value
	public static class ChecklistEvaluation
	{
		TripChecklist checklist;
		boolean loggedIn;
		boolean ready;
		int requiredSatisfied;
		int requiredTotal;
		int conditionsSatisfied;
		int conditionsTotal;
		int remindersChecked;
		int remindersTotal;
		List<ItemEvaluation> items;
		List<ItemEvaluation> itemsSortedMissingFirst;
		List<ConditionCheck> conditions;
		List<ReminderCheck> reminders;
		Map<Integer, BankHighlightHint> bankHighlightsByItemId;

		public ChecklistEvaluation(
			TripChecklist checklist,
			boolean loggedIn,
			boolean ready,
			int requiredSatisfied,
			int requiredTotal,
			int conditionsSatisfied,
			int conditionsTotal,
			int remindersChecked,
			int remindersTotal,
			List<ItemEvaluation> items,
			List<ConditionCheck> conditions,
			List<ReminderCheck> reminders,
			Map<Integer, BankHighlightHint> bankHighlightsByItemId)
		{
			this.checklist = checklist;
			this.loggedIn = loggedIn;
			this.ready = ready;
			this.requiredSatisfied = requiredSatisfied;
			this.requiredTotal = requiredTotal;
			this.conditionsSatisfied = conditionsSatisfied;
			this.conditionsTotal = conditionsTotal;
			this.remindersChecked = remindersChecked;
			this.remindersTotal = remindersTotal;
			this.items = items;
			this.conditions = conditions;
			this.reminders = reminders;
			this.bankHighlightsByItemId = bankHighlightsByItemId;

			List<ItemEvaluation> sorted = new ArrayList<>(items);
			sorted.sort(Comparator.comparingInt(ChecklistEvaluator::displayOrderRank));
			this.itemsSortedMissingFirst = Collections.unmodifiableList(sorted);
		}

		@Nullable
		public BankHighlightHint getBankHighlight(int canonicalItemId)
		{
			return bankHighlightsByItemId.get(canonicalItemId);
		}

		public int getMissingRequiredTotal()
		{
			return (requiredTotal - requiredSatisfied)
				+ (conditionsTotal - conditionsSatisfied)
				+ (remindersTotal - remindersChecked);
		}
	}

	private ChecklistEvaluator()
	{
	}

	public static ChecklistEvaluation evaluate(TripChecklist checklist, PlayerLoadoutSnapshot snapshot)
	{
		return evaluate(checklist, snapshot, true, Collections.emptySet());
	}

	public static ChecklistEvaluation evaluate(TripChecklist checklist, PlayerLoadoutSnapshot snapshot, boolean highlightBestOwnedOnly)
	{
		return evaluate(checklist, snapshot, highlightBestOwnedOnly, Collections.emptySet());
	}

	public static ChecklistEvaluation evaluate(
		TripChecklist checklist,
		PlayerLoadoutSnapshot snapshot,
		boolean highlightBestOwnedOnly,
		@Nullable Set<String> checkedReminders)
	{
		List<ChecklistItem> sourceItems = checklist.getItems() != null ? checklist.getItems() : Collections.emptyList();
		List<ItemEvaluation> itemEvals = new ArrayList<>(sourceItems.size());
		List<ConditionCheck> conditions = new ArrayList<>(8);
		List<ReminderCheck> reminderChecks = new ArrayList<>();
		Map<Integer, BankHighlightHint> bankHighlights = new HashMap<>();

		int reqTotal = 0;
		int reqSat = 0;

		for (ChecklistItem item : sourceItems)
		{
			int requiredQty = Math.max(1, item.getQuantity());
			if (!item.isOptional())
			{
				reqTotal++;
			}

			int owned = 0;
			int inBank = 0;
			boolean unlimitedSatisfied = false;
			int recommendedItemId = item.getDisplayIconId();
			boolean recommendedFromBank = false;
			ItemGroup group = item.resolveGroup();

			if (snapshot.isLoggedIn())
			{
				CountResult ownedResult = countMatching(item, snapshot);
				owned = ownedResult.count;
				unlimitedSatisfied = ownedResult.unlimitedSatisfied;

				if (group != null)
				{
					inBank = countUsableInBank(group, snapshot);
					int carriedBest = bestCarriedId(item, group, snapshot);
					boolean multiPieceOutfit = item.getScope() == ItemSlotScope.EQUIPMENT && requiredQty > 1;
					int bestBank = -1;
					if (!snapshot.isUltimateIronman())
					{
						Map<Integer, Integer> bankPool = snapshot.getBankCounts();
						if (multiPieceOutfit && !snapshot.getEquipmentCounts().isEmpty() && bankPool != null && !bankPool.isEmpty())
						{
							Map<Integer, Integer> unwornBank = new HashMap<>(bankPool);
							unwornBank.keySet().removeAll(snapshot.getEquipmentCounts().keySet());
							bestBank = group.bestUsableInPool(snapshot, unwornBank);
						}
						else
						{
							bestBank = group.bestUsableInPool(snapshot, bankPool);
						}
					}

					if (!unlimitedSatisfied && owned < requiredQty && bestBank > 0)
					{
						recommendedItemId = bestBank;
						recommendedFromBank = true;
					}
					else if (carriedBest > 0)
					{
						recommendedItemId = carriedBest;
					}
					else if (bestBank > 0)
					{
						recommendedItemId = bestBank;
						recommendedFromBank = true;
					}
					else
					{
						recommendedItemId = group.bestUsableTheoretical(snapshot);
					}
				}
				else
				{
					inBank = countInMap(item, snapshot.getBankCounts()).count;
					if (owned <= 0 && !snapshot.isUltimateIronman() && inBank > 0)
					{
						recommendedFromBank = true;
					}
				}
			}

			int effectiveOwned = unlimitedSatisfied ? requiredQty : owned;
			ItemStatus status;
			if (!snapshot.isLoggedIn())
			{
				status = item.isOptional() ? ItemStatus.OPTIONAL_MISSING : ItemStatus.MISSING;
			}
			else if (effectiveOwned >= requiredQty)
			{
				status = ItemStatus.SATISFIED;
			}
			else if (effectiveOwned > 0)
			{
				status = item.isOptional() ? ItemStatus.OPTIONAL_MISSING : ItemStatus.PARTIAL;
			}
			else
			{
				status = item.isOptional() ? ItemStatus.OPTIONAL_MISSING : ItemStatus.MISSING;
			}

			if (!item.isOptional() && status == ItemStatus.SATISFIED)
			{
				reqSat++;
			}

			ItemEvaluation eval = new ItemEvaluation(
				item,
				status,
				effectiveOwned,
				requiredQty,
				inBank,
				unlimitedSatisfied,
				recommendedItemId,
				recommendedFromBank
			);
			itemEvals.add(eval);

			if (snapshot.isLoggedIn() && status != ItemStatus.SATISFIED)
			{
				int missingQty = eval.getMissingCount();
				boolean multiPieceOutfit = item.getScope() == ItemSlotScope.EQUIPMENT && requiredQty > 1;
				Set<Integer> excludeWorn = multiPieceOutfit
					? snapshot.getEquipmentCounts().keySet()
					: null;
				Iterable<Integer> targetIds = group != null
					? group.selectBestBankHighlightIds(snapshot, snapshot.getBankCounts(), excludeWorn, missingQty, highlightBestOwnedOnly, multiPieceOutfit)
					: item.getMatchingItemIds();

				for (int matchId : targetIds)
				{
					int hintQty = (group != null && group.satisfiesFullQuantity(matchId)) ? 1 : missingQty;
					BankHighlightHint hint = new BankHighlightHint(item.getLabel(), hintQty, item.isOptional());
					BankHighlightHint existing = bankHighlights.get(matchId);
					// Required highlights always take priority over optional highlights on the same item ID.
					if (existing == null || (existing.isOptional() && !hint.isOptional())
						|| (existing.isOptional() == hint.isOptional() && hint.getMissingCount() > existing.getMissingCount()))
					{
						bankHighlights.put(matchId, hint);
					}
				}
			}
		}

		if (checklist.getRequiredSpellbook() != null && checklist.getRequiredSpellbook() != SpellbookType.ANY)
		{
			boolean sat = snapshot.isLoggedIn() && snapshot.getActiveSpellbook() == checklist.getRequiredSpellbook();
			conditions.add(new ConditionCheck(
				"Spellbook",
				snapshot.isLoggedIn() ? snapshot.getActiveSpellbook().getDisplayName() : "Logged out",
				checklist.getRequiredSpellbook().getDisplayName(),
				sat
			));
		}

		if (checklist.getMinPrayerPercent() > 0)
		{
			boolean sat = snapshot.isLoggedIn() && snapshot.getPrayerPercent() >= checklist.getMinPrayerPercent();
			conditions.add(new ConditionCheck(
				"Prayer",
				snapshot.isLoggedIn() ? snapshot.getPrayerPercent() + "%" : "Logged out",
				">= " + checklist.getMinPrayerPercent() + "%",
				sat
			));
		}

		if (checklist.getMinRunEnergy() > 0)
		{
			boolean sat = snapshot.isLoggedIn() && snapshot.getRunEnergyPercent() >= checklist.getMinRunEnergy();
			conditions.add(new ConditionCheck(
				"Run Energy",
				snapshot.isLoggedIn() ? snapshot.getRunEnergyPercent() + "%" : "Logged out",
				">= " + checklist.getMinRunEnergy() + "%",
				sat
			));
		}

		if (checklist.getMinSpecPercent() > 0)
		{
			boolean sat = snapshot.isLoggedIn() && snapshot.getSpecEnergyPercent() >= checklist.getMinSpecPercent();
			conditions.add(new ConditionCheck(
				"Special Attack",
				snapshot.isLoggedIn() ? snapshot.getSpecEnergyPercent() + "%" : "Logged out",
				">= " + checklist.getMinSpecPercent() + "%",
				sat
			));
		}

		if (checklist.getMinFreeSlots() > 0)
		{
			boolean sat = snapshot.isLoggedIn() && snapshot.getFreeInventorySlots() >= checklist.getMinFreeSlots();
			conditions.add(new ConditionCheck(
				"Free Inv Slots",
				snapshot.isLoggedIn() ? snapshot.getFreeInventorySlots() + " free" : "Logged out",
				">= " + checklist.getMinFreeSlots(),
				sat
			));
		}

		if (checklist.isCheckRangedAmmo())
		{
			if (!snapshot.isLoggedIn())
			{
				conditions.add(new ConditionCheck("Ammo Slot", "Logged out", "Equipped", false));
			}
			else if (!UnchargedItemDetector.needsAmmoSlot(snapshot.getEquippedWeaponId()))
			{
				conditions.add(new ConditionCheck("Ammo Slot", "Self-contained", "OK", true));
			}
			else
			{
				int ammoId = snapshot.getEquippedAmmoId();
				boolean sat = ammoId > 0 && !UnchargedItemDetector.isBlessingItem(ammoId);
				conditions.add(new ConditionCheck(
					"Ammo Slot",
					sat ? "Equipped" : "Empty",
					"Arrows / Bolts",
					sat
				));
			}
		}

		if (snapshot.isLoggedIn())
		{
			for (String warning : UnchargedItemDetector.detectCarriedWarnings(checklist, snapshot))
			{
				conditions.add(new ConditionCheck("Charge Warning", warning, "Recharge / Refill", false));
			}
		}

		if (checklist.getReminders() != null)
		{
			for (String reminder : checklist.getReminders())
			{
				if (reminder == null || reminder.trim().isEmpty())
				{
					continue;
				}
				String clean = reminder.trim();
				boolean isChecked = checkedReminders != null && checkedReminders.contains(clean);
				reminderChecks.add(new ReminderCheck(clean, isChecked));
			}
		}

		int condTotal = conditions.size();
		int condSat = 0;
		for (ConditionCheck cond : conditions)
		{
			if (cond.isSatisfied())
			{
				condSat++;
			}
		}

		int remTotal = reminderChecks.size();
		int remChecked = 0;
		for (ReminderCheck rem : reminderChecks)
		{
			if (rem.isChecked())
			{
				remChecked++;
			}
		}

		boolean ready = snapshot.isLoggedIn() && reqSat == reqTotal && condSat == condTotal && remChecked == remTotal;
		return new ChecklistEvaluation(
			checklist,
			snapshot.isLoggedIn(),
			ready,
			reqSat,
			reqTotal,
			condSat,
			condTotal,
			remChecked,
			remTotal,
			Collections.unmodifiableList(itemEvals),
			Collections.unmodifiableList(conditions),
			Collections.unmodifiableList(reminderChecks),
			Collections.unmodifiableMap(bankHighlights)
		);
	}

	private static int displayOrderRank(ItemEvaluation eval)
	{
		switch (eval.getStatus())
		{
			case MISSING:
				return 0;
			case PARTIAL:
				return 1;
			case OPTIONAL_MISSING:
				return eval.isRecommendedFromBank() ? 2 : 3;
			case SATISFIED:
			default:
				return 4;
		}
	}

	private static int bestCarriedId(ChecklistItem item, ItemGroup group, PlayerLoadoutSnapshot snapshot)
	{
		ItemSlotScope scope = item.getScope() != null ? item.getScope() : ItemSlotScope.ANY;
		int wornBest = -1;
		int invBest = -1;
		if (scope == ItemSlotScope.ANY || scope == ItemSlotScope.EQUIPMENT)
		{
			wornBest = group.bestAnyInPool(snapshot.getEquipmentCounts());
		}
		if (scope == ItemSlotScope.ANY || scope == ItemSlotScope.INVENTORY)
		{
			invBest = group.bestAnyInPool(snapshot.getInventoryCounts());
		}
		if (wornBest <= 0)
		{
			return invBest;
		}
		if (invBest <= 0)
		{
			return wornBest;
		}
		return group.optionIndex(invBest) < group.optionIndex(wornBest) ? invBest : wornBest;
	}

	private static int countUsableInBank(ItemGroup group, PlayerLoadoutSnapshot snapshot)
	{
		Map<Integer, Integer> bank = snapshot.getBankCounts();
		if (bank == null || bank.isEmpty())
		{
			return 0;
		}
		int sum = 0;
		for (ItemGroup.ItemOption opt : group.getOptions())
		{
			if (opt.isUsableBy(snapshot))
			{
				sum += bank.getOrDefault(opt.getItemId(), 0);
			}
		}
		return sum;
	}

	private static CountResult countMatching(ChecklistItem item, PlayerLoadoutSnapshot snapshot)
	{
		ItemSlotScope scope = item.getScope() != null ? item.getScope() : ItemSlotScope.ANY;
		int total = 0;
		boolean unlimited = false;

		if (scope == ItemSlotScope.ANY || scope == ItemSlotScope.INVENTORY)
		{
			CountResult inv = countInMap(item, snapshot.getInventoryCounts());
			total += inv.count;
			unlimited |= inv.unlimitedSatisfied;
		}
		if (scope == ItemSlotScope.ANY || scope == ItemSlotScope.EQUIPMENT)
		{
			CountResult worn = countInMap(item, snapshot.getEquipmentCounts());
			total += worn.count;
			unlimited |= worn.unlimitedSatisfied;
		}
		if (item.isCheckRunePouch())
		{
			CountResult pouch = countInMap(item, snapshot.getRunePouchCounts());
			total += pouch.count;
			unlimited |= pouch.unlimitedSatisfied;
		}

		return new CountResult(total, unlimited);
	}

	private static CountResult countInMap(ChecklistItem item, Map<Integer, Integer> counts)
	{
		if (counts == null || counts.isEmpty())
		{
			return new CountResult(0, false);
		}
		ItemGroup group = item.resolveGroup();
		if (group != null)
		{
			int sum = 0;
			boolean unlimited = false;
			for (int id : group.getItemIds())
			{
				int qty = counts.getOrDefault(id, 0);
				if (qty > 0)
				{
					sum += qty;
					if (group.satisfiesFullQuantity(id))
					{
						unlimited = true;
					}
				}
			}
			return new CountResult(sum, unlimited);
		}

		int id = item.getItemId();
		if (id <= 0)
		{
			return new CountResult(0, false);
		}
		return new CountResult(counts.getOrDefault(id, 0), false);
	}

	@Value
	private static class CountResult
	{
		int count;
		boolean unlimitedSatisfied;
	}
}
