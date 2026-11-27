package com.tripchecklist.data;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TripChecklist
{
	private String id;
	private String name;
	@Builder.Default
	private ChecklistCategory category = ChecklistCategory.CUSTOM;
	private boolean builtIn;
	@Builder.Default
	private SpellbookType requiredSpellbook = SpellbookType.ANY;
	private int minPrayerPercent;
	private int minRunEnergy;
	private int minSpecPercent;
	private int minFreeSlots;
	private boolean checkRangedAmmo;
	@Builder.Default
	private String notes = "";
	@Builder.Default
	private List<ChecklistItem> items = new ArrayList<>();
	@Builder.Default
	private List<String> reminders = new ArrayList<>();

	public TripChecklist copyAsCustom(String newId, String newName)
	{
		List<ChecklistItem> copiedItems = new ArrayList<>(items != null ? items.size() : 0);
		if (items != null)
		{
			for (ChecklistItem item : items)
			{
				copiedItems.add(item.toBuilder().build());
			}
		}
		List<String> copiedReminders = reminders != null ? new ArrayList<>(reminders) : new ArrayList<>();
		return TripChecklist.builder()
			.id(newId)
			.name(newName)
			.category(category != null ? category : ChecklistCategory.CUSTOM)
			.builtIn(false)
			.requiredSpellbook(requiredSpellbook != null ? requiredSpellbook : SpellbookType.ANY)
			.minPrayerPercent(minPrayerPercent)
			.minRunEnergy(minRunEnergy)
			.minSpecPercent(minSpecPercent)
			.minFreeSlots(minFreeSlots)
			.checkRangedAmmo(checkRangedAmmo)
			.notes(notes != null ? notes : "")
			.items(copiedItems)
			.reminders(copiedReminders)
			.build();
	}
}
