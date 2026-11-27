package com.tripchecklist.logic;

import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
		List<ItemEvaluation> items;
		List<ConditionCheck> conditions;
		Map<Integer, BankHighlightHint> bankHighlightsByItemId;

		@Nullable
		public BankHighlightHint getBankHighlight(int canonicalItemId)
		{
			return bankHighlightsByItemId.get(canonicalItemId);
		}

		public int getMissingRequiredTotal()
		{
			return (requiredTotal - requiredSatisfied) + (conditionsTotal - conditionsSatisfied);
		}
	}

	private ChecklistEvaluator()
	{
	}

	public static ChecklistEvaluation evaluate(TripChecklist checklist, PlayerLoadoutSnapshot snapshot)
	{
		return evaluate(checklist, snapshot, true);
	}

	public static ChecklistEvaluation evaluate(TripChecklist checklist, PlayerLoadoutSnapshot snapshot, boolean highlightBestOwnedOnly)
	{
		List<ChecklistItem> sourceItems = checklist.getItems() != null ? checklist.getItems() : Collections.emptyList();
		List<ItemEvaluation> itemEvals = new ArrayList<>(sourceItems.size());
		List<ConditionCheck> conditions = new ArrayList<>(4);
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
					if (carriedBest > 0)
					{
						recommendedItemId = carriedBest;
					}
					else
					{
						int bestBank = !snapshot.isUltimateIronman()
							? group.bestUsableInPool(snapshot, snapshot.getBankCounts())
							: -1;
						if (bestBank > 0)
						{
							recommendedItemId = bestBank;
							recommendedFromBank = true;
						}
						else
						{
							recommendedItemId = group.bestUsableTheoretical(snapshot);
						}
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
				BankHighlightHint hint = new BankHighlightHint(item.getLabel(), missingQty, item.isOptional());
				java.util.Set<Integer> excludeWorn = (item.getScope() == ItemSlotScope.EQUIPMENT && requiredQty > 1)
					? snapshot.getEquipmentCounts().keySet()
					: null;
				Iterable<Integer> targetIds = group != null
					? group.selectBestBankHighlightIds(snapshot, snapshot.getBankCounts(), excludeWorn, missingQty, highlightBestOwnedOnly)
					: item.getMatchingItemIds();

				for (int matchId : targetIds)
				{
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

		int condTotal = conditions.size();
		int condSat = 0;
		for (ConditionCheck cond : conditions)
		{
			if (cond.isSatisfied())
			{
				condSat++;
			}
		}

		boolean ready = snapshot.isLoggedIn() && reqSat == reqTotal && condSat == condTotal;
		return new ChecklistEvaluation(
			checklist,
			snapshot.isLoggedIn(),
			ready,
			reqSat,
			reqTotal,
			condSat,
			condTotal,
			Collections.unmodifiableList(itemEvals),
			Collections.unmodifiableList(conditions),
			Collections.unmodifiableMap(bankHighlights)
		);
	}

	private static int bestCarriedId(ChecklistItem item, ItemGroup group, PlayerLoadoutSnapshot snapshot)
	{
		ItemSlotScope scope = item.getScope() != null ? item.getScope() : ItemSlotScope.ANY;
		int best = -1;
		if (scope == ItemSlotScope.ANY || scope == ItemSlotScope.EQUIPMENT)
		{
			best = group.bestAnyInPool(snapshot.getEquipmentCounts());
		}
		if (best <= 0 && (scope == ItemSlotScope.ANY || scope == ItemSlotScope.INVENTORY))
		{
			best = group.bestAnyInPool(snapshot.getInventoryCounts());
		}
		return best;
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
