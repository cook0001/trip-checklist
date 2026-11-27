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
	@Builder.Default
	private String notes = "";
	@Builder.Default
	private List<ChecklistItem> items = new ArrayList<>();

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
		return TripChecklist.builder()
			.id(newId)
			.name(newName)
			.category(category == ChecklistCategory.CUSTOM ? ChecklistCategory.CUSTOM : category)
			.builtIn(false)
			.requiredSpellbook(requiredSpellbook != null ? requiredSpellbook : SpellbookType.ANY)
			.minPrayerPercent(minPrayerPercent)
			.minRunEnergy(minRunEnergy)
			.minSpecPercent(minSpecPercent)
			.notes(notes != null ? notes : "")
			.items(copiedItems)
			.build();
	}
}
