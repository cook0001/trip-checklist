package com.tripchecklist;

import com.tripchecklist.data.BuiltInPresets;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import com.tripchecklist.logic.ChecklistSerializer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.http.api.RuneLiteAPI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ChecklistSerializerTest
{
	private final ChecklistSerializer serializer = new ChecklistSerializer(RuneLiteAPI.GSON);

	@Test
	public void roundTripsCustomChecklistsAndSingleExportImport()
	{
		TripChecklist preset = BuiltInPresets.all().get(0);
		String exported = serializer.exportSingleJson(preset);
		assertTrue(exported.contains("Herb Run"));

		TripChecklist imported = serializer.importSingleJson(exported);
		assertFalse("Imported checklist must always become custom (builtIn=false)", imported.isBuiltIn());
		assertTrue(imported.getId().startsWith("custom-"));
		assertEquals(preset.getName(), imported.getName());
		assertEquals(preset.getItems().size(), imported.getItems().size());

		String listJson = serializer.serializeCustomList(Collections.singletonList(imported));
		List<TripChecklist> restored = serializer.deserializeCustomList(listJson);
		assertEquals(1, restored.size());
		assertEquals(imported.getId(), restored.get(0).getId());
		assertEquals(imported.getItems().size(), restored.get(0).getItems().size());
	}

	@Test
	public void handlesMalformedAndOutOfRangeJsonSafely()
	{
		assertTrue(serializer.deserializeCustomList("").isEmpty());
		assertTrue(serializer.deserializeCustomList("not valid json").isEmpty());

		TripChecklist clamped = serializer.importSingleJson(
			"{\"name\":\"Clamped\",\"category\":\"BOSSING\",\"requiredSpellbook\":\"ANCIENT\",\"minPrayerPercent\":150,\"minRunEnergy\":-20,\"minFreeSlots\":50,\"checkRangedAmmo\":true,\"reminders\":[\"Set quick-prayers\",\"  \",\"Check cannon\"],\"items\":[]}"
		);
		assertEquals(ChecklistCategory.BOSSING, clamped.getCategory());
		assertEquals(SpellbookType.ANCIENT, clamped.getRequiredSpellbook());
		assertEquals(100, clamped.getMinPrayerPercent());
		assertEquals(0, clamped.getMinRunEnergy());
		assertEquals(28, clamped.getMinFreeSlots());
		assertTrue(clamped.isCheckRangedAmmo());
		assertEquals(Arrays.asList("Set quick-prayers", "Check cannon"), clamped.getReminders());

		String reserialized = serializer.serializeCustomList(Collections.singletonList(clamped));
		List<TripChecklist> restored = serializer.deserializeCustomList(reserialized);
		assertEquals(1, restored.size());
		assertEquals(28, restored.get(0).getMinFreeSlots());
		assertTrue(restored.get(0).isCheckRangedAmmo());
		assertEquals(Arrays.asList("Set quick-prayers", "Check cannon"), restored.get(0).getReminders());
	}

	@Test
	public void deduplicatesRemindersWhilePreservingOrder()
	{
		TripChecklist dup = TripChecklist.builder()
			.id("preset-old")
			.name("Reminders Dedup")
			.category(ChecklistCategory.CUSTOM)
			.reminders(Arrays.asList("Bring spade", "Drink stamina", "Bring spade", "Drink stamina"))
			.build();
		TripChecklist clean = serializer.importSingleJson(serializer.exportSingleJson(dup));
		assertEquals(Arrays.asList("Bring spade", "Drink stamina"), clean.getReminders());
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsEmptySingleImport()
	{
		serializer.importSingleJson("   ");
	}
}
