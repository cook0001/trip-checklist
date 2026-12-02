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
		always.put(ItemID.TOXIC_BLOWPIPE_ORNAMENT, "Toxic blowpipe is unloaded");
		always.put(ItemID.SERPENTINE_HELM, "Serpentine helm is uncharged");
		always.put(ItemID.SERPENTINE_HELM_CYAN, "Tanzanite helm is uncharged");
		always.put(ItemID.SERPENTINE_HELM_RED, "Magma helm is uncharged");
		always.put(ItemID.BOW_OF_FAERDHINEN_INACTIVE, "Bow of faerdhinen is inactive");
		always.put(ItemID.ARCLIGHT_INACTIVE, "Arclight is uncharged");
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
		selfContained.add(ItemID.TOXIC_BLOWPIPE_ORNAMENT);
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
		selfContained.add(ItemID.CRYSTAL_BOW_2500);
		selfContained.add(ItemID.VENATOR_BOW);
		selfContained.add(ItemID.VENATOR_BOW_UNCHARGED);
		selfContained.add(ItemID.VENATOR_BOW_ORNAMENT);
		selfContained.add(ItemID.VENATOR_BOW_ORNAMENT_UNCHARGED);
		selfContained.add(ItemID.WILD_CAVE_BOW_CHARGED);
		selfContained.add(ItemID.WILD_CAVE_BOW_UNCHARGED);
		selfContained.add(ItemID.WILD_CAVE_WEBWEAVER_CHARGED);
		selfContained.add(ItemID.WILD_CAVE_WEBWEAVER_UNCHARGED);
		selfContained.add(ItemID.TONALZTICS_OF_RALOS_CHARGED);
		selfContained.add(ItemID.TONALZTICS_OF_RALOS_UNCHARGED);
		selfContained.add(ItemID.CHINCHOMPA_CAPTURED);
		selfContained.add(ItemID.CHINCHOMPA_BIG_CAPTURED);
		selfContained.add(ItemID.CHINCHOMPA_BLACK);
		selfContained.add(ItemID.BRONZE_DART);
		selfContained.add(ItemID.IRON_DART);
		selfContained.add(ItemID.STEEL_DART);
		selfContained.add(ItemID.MITHRIL_DART);
		selfContained.add(ItemID.ADAMANT_DART);
		selfContained.add(ItemID.RUNE_DART);
		selfContained.add(ItemID.AMETHYST_DART);
		selfContained.add(ItemID.DRAGON_DART);
		selfContained.add(ItemID.BRONZE_KNIFE);
		selfContained.add(ItemID.IRON_KNIFE);
		selfContained.add(ItemID.STEEL_KNIFE);
		selfContained.add(ItemID.BLACK_KNIFE);
		selfContained.add(ItemID.MITHRIL_KNIFE);
		selfContained.add(ItemID.ADAMANT_KNIFE);
		selfContained.add(ItemID.RUNE_KNIFE);
		selfContained.add(ItemID.DRAGON_KNIFE);
		selfContained.add(ItemID.BRONZE_THROWNAXE);
		selfContained.add(ItemID.IRON_THROWNAXE);
		selfContained.add(ItemID.STEEL_THROWNAXE);
		selfContained.add(ItemID.MITHRIL_THROWNAXE);
		selfContained.add(ItemID.RUNE_THROWNAXE);
		selfContained.add(ItemID.DRAGON_THROWNAXE);
		selfContained.add(ItemID.MORRIGANS_JAVELIN);
		SELF_CONTAINED_RANGED_WEAPONS = Collections.unmodifiableSet(selfContained);
	}

	private static final Set<Integer> NON_AMMO_SLOT_ITEMS = Set.of(
		ItemID.BLESSING_SARADOMIN,
		ItemID.BLESSING_ZAMORAK,
		ItemID.BLESSING_GUTHIX,
		ItemID.BLESSING_ARMADYL,
		ItemID.BLESSING_BANDOS,
		ItemID.BLESSING_ZAROS,
		ItemID.ZEAH_BLESSING_EASY,
		ItemID.ZEAH_BLESSING_MEDIUM,
		ItemID.ZEAH_BLESSING_HARD,
		ItemID.ZEAH_BLESSING_ELITE,
		ItemID.CRYSTAL_BLESSING,
		ItemID.GRAPE_BLESSING
	);

	public static boolean isBlessingItem(int itemId)
	{
		return NON_AMMO_SLOT_ITEMS.contains(itemId);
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
