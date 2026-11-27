package com.tripchecklist;

import com.tripchecklist.data.BuiltInPresets;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.TripChecklist;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.runelite.client.util.ImageUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class BuiltInPresetsTest
{
	@Test
	public void everyPresetHasUniqueIdAndValidItems()
	{
		List<TripChecklist> presets = BuiltInPresets.all();
		assertTrue("Expected at least 27 curated built-in presets", presets.size() >= 27);

		Set<String> ids = new HashSet<>();
		Set<ChecklistCategory> coveredCategories = EnumSet.noneOf(ChecklistCategory.class);
		for (TripChecklist preset : presets)
		{
			assertNotNull(preset.getId());
			assertTrue("Duplicate preset id: " + preset.getId(), ids.add(preset.getId()));
			assertTrue("Built-in preset must set builtIn=true: " + preset.getId(), preset.isBuiltIn());
			assertNotNull(preset.getName());
			assertFalse(preset.getName().trim().isEmpty());
			assertNotNull(preset.getCategory());
			coveredCategories.add(preset.getCategory());
			assertNotNull(preset.getRequiredSpellbook());
			assertTrue("minFreeSlots out of range on " + preset.getId(),
				preset.getMinFreeSlots() >= 0 && preset.getMinFreeSlots() <= PlayerLoadoutSnapshot.INVENTORY_CAPACITY);
			assertNotNull(preset.getItems());
			assertFalse("Preset must contain items: " + preset.getId(), preset.getItems().isEmpty());

			if (preset.getReminders() != null)
			{
				for (String reminder : preset.getReminders())
				{
					assertNotNull(reminder);
					assertFalse("Blank reminder on " + preset.getId(), reminder.trim().isEmpty());
				}
			}

			for (ChecklistItem item : preset.getItems())
			{
				assertNotNull(item.getLabel());
				assertFalse(item.getLabel().trim().isEmpty());
				assertTrue("Quantity must be positive on " + item.getLabel(), item.getQuantity() >= 1);
				assertTrue("Display icon ID must be valid on " + item.getLabel(), item.getDisplayIconId() > 0);
				assertFalse("Item must match at least one item ID: " + item.getLabel(), item.getMatchingItemIds().isEmpty());
				if (item.getGroupId() != null)
				{
					assertNotNull("Unknown ItemGroup on " + item.getLabel(), item.resolveGroup());
				}
			}
		}

		for (ChecklistCategory cat : ChecklistCategory.values())
		{
			if (cat != ChecklistCategory.CUSTOM)
			{
				assertTrue("Expected built-in presets for category " + cat, coveredCategories.contains(cat));
			}
		}
	}

	@Test
	public void everyItemGroupHasValidIdsAndLookup()
	{
		for (ItemGroup group : ItemGroup.values())
		{
			assertFalse("Empty group: " + group, group.getItemIds().isEmpty());
			assertTrue("Invalid icon id on " + group, group.getIconItemId() > 0);
			assertEquals(group, ItemGroup.fromName(group.name()));
			for (int unlimitedId : group.getFullSatisfyItemIds())
			{
				assertTrue("Full-satisfy ID must be part of group " + group, group.matches(unlimitedId));
			}
		}
	}

	@Test
	public void pluginIconsAreValidCompactPngs() throws IOException
	{
		BufferedImage sidebarIcon = ImageUtil.loadImageResource(TripChecklistPlugin.class, "/com/tripchecklist/icon.png");
		assertNotNull("Sidebar icon missing", sidebarIcon);
		assertEquals(16, sidebarIcon.getWidth());
		assertEquals(16, sidebarIcon.getHeight());

		File rootIconFile = new File("icon.png");
		assertTrue("Repository root icon.png missing", rootIconFile.isFile());
		BufferedImage hubIcon = ImageIO.read(rootIconFile);
		assertNotNull("Repository root icon.png invalid", hubIcon);
		assertTrue("Plugin Hub icon width must be <= 48", hubIcon.getWidth() > 0 && hubIcon.getWidth() <= 48);
		assertTrue("Plugin Hub icon height must be <= 72", hubIcon.getHeight() > 0 && hubIcon.getHeight() <= 72);
	}
}
