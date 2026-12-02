package com.tripchecklist.logic;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ChecklistSerializer
{
	private final Gson compactGson;
	private final Gson prettyGson;

	public ChecklistSerializer(Gson injectedGson)
	{
		this.compactGson = injectedGson;
		this.prettyGson = injectedGson.newBuilder().setPrettyPrinting().create();
	}

	public String serializeCustomList(List<TripChecklist> checklists)
	{
		TripChecklist[] array = checklists != null
			? checklists.toArray(new TripChecklist[0])
			: new TripChecklist[0];
		return compactGson.toJson(array, TripChecklist[].class);
	}

	public List<TripChecklist> deserializeCustomList(String json)
	{
		if (json == null || json.trim().isEmpty())
		{
			return new ArrayList<>();
		}
		try
		{
			TripChecklist[] parsed = compactGson.fromJson(json, TripChecklist[].class);
			if (parsed == null)
			{
				return new ArrayList<>();
			}
			List<TripChecklist> clean = new ArrayList<>(parsed.length);
			for (TripChecklist checklist : parsed)
			{
				TripChecklist normalized = normalizeImported(checklist, false);
				if (normalized != null)
				{
					clean.add(normalized);
				}
			}
			return clean;
		}
		catch (JsonParseException ex)
		{
			return new ArrayList<>();
		}
	}

	public String exportSingleJson(TripChecklist checklist)
	{
		TripChecklist exportCopy = checklist.copyAsCustom(checklist.getId(), checklist.getName());
		return prettyGson.toJson(exportCopy);
	}

	public TripChecklist importSingleJson(String json)
	{
		if (json == null || json.trim().isEmpty())
		{
			throw new IllegalArgumentException("JSON input is empty.");
		}
		TripChecklist parsed;
		try
		{
			parsed = compactGson.fromJson(json.trim(), TripChecklist.class);
		}
		catch (JsonParseException ex)
		{
			throw new IllegalArgumentException("Invalid JSON format: " + ex.getMessage(), ex);
		}
		TripChecklist normalized = normalizeImported(parsed, true);
		if (normalized == null)
		{
			throw new IllegalArgumentException("JSON does not describe a valid Trip Checklist.");
		}
		return normalized;
	}

	private static TripChecklist normalizeImported(TripChecklist raw, boolean forceNewId)
	{
		if (raw == null || raw.getName() == null || raw.getName().trim().isEmpty())
		{
			return null;
		}
		String id = (!forceNewId && raw.getId() != null && !raw.getId().trim().isEmpty() && !raw.getId().startsWith("preset-"))
			? raw.getId().trim()
			: "custom-" + UUID.randomUUID().toString().substring(0, 8);

		List<ChecklistItem> cleanItems = new ArrayList<>();
		if (raw.getItems() != null)
		{
			for (ChecklistItem item : raw.getItems())
			{
				if (item == null)
				{
					continue;
				}
				ItemGroup group = item.resolveGroup();
				if (group == null && item.getItemId() <= 0)
				{
					continue;
				}
				String label = item.getLabel() != null && !item.getLabel().trim().isEmpty()
					? item.getLabel().trim()
					: (group != null ? group.getDisplayName() : ("Item #" + item.getItemId()));
				cleanItems.add(ChecklistItem.builder()
					.label(label)
					.itemId(item.getItemId() > 0 ? item.getItemId() : (group != null ? group.getIconItemId() : -1))
					.groupId(group != null ? group.name() : null)
					.quantity(Math.max(1, item.getQuantity()))
					.scope(item.getScope() != null ? item.getScope() : ItemSlotScope.ANY)
					.optional(item.isOptional())
					.checkRunePouch(item.isCheckRunePouch())
					.build());
			}
		}

		List<String> cleanReminders = new ArrayList<>();
		if (raw.getReminders() != null)
		{
			java.util.Set<String> seenReminders = new java.util.HashSet<>();
			for (String r : raw.getReminders())
			{
				if (r != null && !r.trim().isEmpty())
				{
					String clean = r.trim();
					if (seenReminders.add(clean))
					{
						cleanReminders.add(clean);
					}
				}
			}
		}

		return TripChecklist.builder()
			.id(id)
			.name(raw.getName().trim())
			.category(raw.getCategory() != null ? raw.getCategory() : ChecklistCategory.CUSTOM)
			.builtIn(false)
			.requiredSpellbook(raw.getRequiredSpellbook() != null ? raw.getRequiredSpellbook() : SpellbookType.ANY)
			.minPrayerPercent(clampPercent(raw.getMinPrayerPercent()))
			.minRunEnergy(clampPercent(raw.getMinRunEnergy()))
			.minSpecPercent(clampPercent(raw.getMinSpecPercent()))
			.minFreeSlots(Math.max(0, Math.min(28, raw.getMinFreeSlots())))
			.checkRangedAmmo(raw.isCheckRangedAmmo())
			.notes(raw.getNotes() != null ? raw.getNotes().trim() : "")
			.items(cleanItems)
			.reminders(cleanReminders)
			.build();
	}

	private static int clampPercent(int value)
	{
		return Math.max(0, Math.min(100, value));
	}
}
