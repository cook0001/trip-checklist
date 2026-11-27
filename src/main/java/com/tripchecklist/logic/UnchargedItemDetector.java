package com.tripchecklist.logic;

import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.TripChecklist;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;

public final class UnchargedItemDetector
{
	private static final Map<Integer, String> ALWAYS_WARN_ITEMS;
	private static final Map<Integer, ItemGroup> TELEPORT_JEWELRY_ZERO_CHARGE;
	private static final Set<Integer> SELF_CONTAINED_RANGED_WEAPONS;

	static
	{
		Map<Integer, String> always = new LinkedHashMap<>();
		always.put(ItemID.ECTOPHIAL_EMPTY, "Ectophial is empty");
		always.put(ItemID.BOTTOMLESS_COMPOST_BUCKET, "Bottomless compost bucket is empty");
		always.put(ItemID.XERIC_TALISMAN_EMPTY, "Xeric's talisman is uncharged");
		always.put(ItemID.NECKLACE_OF_DIGSITE, "Digsite pendant has 0 charges");
		always.put(ItemID.DRAGONFIRE_SHIELD_UNCHARGED, "Dragonfire shield is uncharged");
		always.put(ItemID.TOXIC_BLOWPIPE, "Toxic blowpipe is unloaded");
		always.put(ItemID.SERPENTINE_HELM, "Serpentine helm is uncharged");
		always.put(ItemID.SERPENTINE_HELM_CYAN, "Tanzanite helm is uncharged");
		always.put(ItemID.SERPENTINE_HELM_RED, "Magma helm is uncharged");
		always.put(ItemID.BOW_OF_FAERDHINEN_INACTIVE, "Bow of faerdhinen is inactive");
		always.put(ItemID.ARCLIGHT_INACTIVE, "Arclight is uncharged");
		always.put(ItemID.CRYSTAL_AXE_INACTIVE, "Crystal axe is inactive");
		always.put(ItemID.CRYSTAL_AXE_2H_INACTIVE, "Crystal 2h axe is inactive");
		always.put(ItemID.CRYSTAL_PICKAXE_INACTIVE, "Crystal pickaxe is inactive");
		always.put(ItemID.CRYSTAL_HARPOON_INACTIVE, "Crystal harpoon is inactive");
		always.put(ItemID.INFERNAL_AXE_EMPTY, "Infernal axe is uncharged");
		always.put(ItemID.INFERNAL_PICKAXE_EMPTY, "Infernal pickaxe is uncharged");
		always.put(ItemID.INFERNAL_HARPOON_EMPTY, "Infernal harpoon is uncharged");
		always.put(ItemID.RING_OF_ENDURANCE_UNCHARGED, "Ring of endurance is uncharged");
		always.put(ItemID.RING_OF_ENDURANCE_NOCHARGES, "Ring of endurance has 0 charges");
		always.put(ItemID.RING_OF_SHADOWS_UNCHARGED, "Ring of shadows is uncharged");
		ALWAYS_WARN_ITEMS = Collections.unmodifiableMap(always);

		// Uncharged stat jewelry only warns when the active checklist expects that teleport group.
		Map<Integer, ItemGroup> teleZero = new HashMap<>();
		teleZero.put(ItemID.AMULET_OF_GLORY, ItemGroup.AMULET_OF_GLORY);
		teleZero.put(ItemID.JEWL_NECKLACE_OF_SKILLS, ItemGroup.SKILLS_NECKLACE);
		teleZero.put(ItemID.JEWL_BRACELET_OF_COMBAT, ItemGroup.COMBAT_BRACELET);
		teleZero.put(ItemID.RING_OF_WEALTH, ItemGroup.RING_OF_WEALTH);
		TELEPORT_JEWELRY_ZERO_CHARGE = Collections.unmodifiableMap(teleZero);

		Set<Integer> selfContained = new HashSet<>();
		selfContained.add(ItemID.TOXIC_BLOWPIPE_LOADED);
		selfContained.add(ItemID.TOXIC_BLOWPIPE_LOADED_ORNAMENT);
		selfContained.add(ItemID.TOXIC_BLOWPIPE);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_ITHELL);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_IORWERTH);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_TRAHAEARN);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_CADARN);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_CRWYS);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_MEILYR);
		selfContained.add(ItemID.BOW_OF_FAERDHINEN_INFINITE_AMLODD);
		selfContained.add(ItemID.CRYSTAL_BOW);
		SELF_CONTAINED_RANGED_WEAPONS = Collections.unmodifiableSet(selfContained);
	}

	private UnchargedItemDetector()
	{
	}

	public static List<String> detectCarriedWarnings(TripChecklist checklist, PlayerLoadoutSnapshot snapshot)
	{
		if (snapshot == null || !snapshot.isLoggedIn())
		{
			return Collections.emptyList();
		}

		Set<Integer> carriedIds = new HashSet<>();
		carriedIds.addAll(snapshot.getInventoryCounts().keySet());
		carriedIds.addAll(snapshot.getEquipmentCounts().keySet());

		List<String> warnings = new ArrayList<>();
		for (Map.Entry<Integer, String> entry : ALWAYS_WARN_ITEMS.entrySet())
		{
			if (carriedIds.contains(entry.getKey()))
			{
				warnings.add(entry.getValue());
			}
		}

		if (checklist != null && checklist.getItems() != null)
		{
			Set<ItemGroup> expectedGroups = new HashSet<>();
			for (ChecklistItem item : checklist.getItems())
			{
				ItemGroup g = item.resolveGroup();
				if (g != null)
				{
					expectedGroups.add(g);
				}
			}
			for (Map.Entry<Integer, ItemGroup> entry : TELEPORT_JEWELRY_ZERO_CHARGE.entrySet())
			{
				if (carriedIds.contains(entry.getKey()) && expectedGroups.contains(entry.getValue()))
				{
					warnings.add(entry.getValue().getDisplayName() + " has 0 charges");
				}
			}
		}

		return warnings;
	}

	public static boolean needsAmmoSlot(int equippedWeaponId)
	{
		if (equippedWeaponId <= 0)
		{
			return true;
		}
		return !SELF_CONTAINED_RANGED_WEAPONS.contains(equippedWeaponId);
	}
}
