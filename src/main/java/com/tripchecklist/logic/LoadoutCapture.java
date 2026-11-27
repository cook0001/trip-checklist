package com.tripchecklist.logic;

import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntFunction;

public final class LoadoutCapture
{
	private LoadoutCapture()
	{
	}

	public static TripChecklist capture(
		String name,
		ChecklistCategory category,
		PlayerLoadoutSnapshot snapshot,
		boolean collapseSmartGroups,
		IntFunction<String> itemNameResolver)
	{
		String cleanName = name != null && !name.trim().isEmpty() ? name.trim() : "Captured Loadout";
		ChecklistCategory cleanCategory = category != null ? category : ChecklistCategory.CUSTOM;
		String id = "custom-" + UUID.randomUUID().toString().substring(0, 8);

		List<ChecklistItem> capturedItems = new ArrayList<>();
		appendContainerItems(capturedItems, snapshot.getEquipmentCounts(), ItemSlotScope.EQUIPMENT, collapseSmartGroups, itemNameResolver);
		appendContainerItems(capturedItems, snapshot.getInventoryCounts(), ItemSlotScope.INVENTORY, collapseSmartGroups, itemNameResolver);

		// Include carried Rune Pouch runes so switching setups preserves pouch contents too.
		if (snapshot.hasRunePouchCarried() && !snapshot.getRunePouchCounts().isEmpty())
		{
			for (Map.Entry<Integer, Integer> entry : snapshot.getRunePouchCounts().entrySet())
			{
				int runeId = entry.getKey();
				int qty = entry.getValue();
				if (runeId <= 0 || qty <= 0)
				{
					continue;
				}
				String runeName = resolveName(runeId, itemNameResolver);
				ChecklistItem existing = findExactInventoryRune(capturedItems, runeId);
				if (existing != null)
				{
					existing.setQuantity(existing.getQuantity() + qty);
					existing.setCheckRunePouch(true);
				}
				else
				{
					capturedItems.add(ChecklistItem.rune(runeName, runeId, qty, false));
				}
			}
		}

		SpellbookType book = snapshot.isLoggedIn() && snapshot.getActiveSpellbook() != null
			? snapshot.getActiveSpellbook()
			: SpellbookType.ANY;

		return TripChecklist.builder()
			.id(id)
			.name(cleanName)
			.category(cleanCategory)
			.builtIn(false)
			.requiredSpellbook(book)
			.notes("Captured from worn gear, inventory, and active spellbook.")
			.items(capturedItems)
			.build();
	}

	private static void appendContainerItems(
		List<ChecklistItem> target,
		Map<Integer, Integer> counts,
		ItemSlotScope scope,
		boolean collapseSmartGroups,
		IntFunction<String> itemNameResolver)
	{
		if (counts == null || counts.isEmpty())
		{
			return;
		}
		Map<ItemGroup, Integer> groupedQuantities = new LinkedHashMap<>();
		for (Map.Entry<Integer, Integer> entry : counts.entrySet())
		{
			int itemId = entry.getKey();
			int qty = entry.getValue();
			if (itemId <= 0 || qty <= 0)
			{
				continue;
			}
			ItemGroup detected = collapseSmartGroups ? ItemGroup.detectForItemId(itemId) : null;
			if (detected != null)
			{
				groupedQuantities.merge(detected, qty, Integer::sum);
			}
			else
			{
				target.add(ChecklistItem.exact(resolveName(itemId, itemNameResolver), itemId, qty, scope, false));
			}
		}
		for (Map.Entry<ItemGroup, Integer> entry : groupedQuantities.entrySet())
		{
			ItemGroup group = entry.getKey();
			target.add(ChecklistItem.group(group.getDisplayName(), group, entry.getValue(), scope, false));
		}
	}

	private static ChecklistItem findExactInventoryRune(List<ChecklistItem> items, int runeId)
	{
		for (ChecklistItem item : items)
		{
			if (item.getGroupId() == null && item.getItemId() == runeId && item.getScope() == ItemSlotScope.INVENTORY)
			{
				return item;
			}
		}
		return null;
	}

	private static String resolveName(int itemId, IntFunction<String> resolver)
	{
		if (resolver != null)
		{
			String resolved = resolver.apply(itemId);
			if (resolved != null && !resolved.trim().isEmpty())
			{
				return resolved.trim();
			}
		}
		return "Item #" + itemId;
	}
}
