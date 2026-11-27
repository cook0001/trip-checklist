package com.tripchecklist;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(TripChecklistConfig.GROUP)
public interface TripChecklistConfig extends Config
{
	String GROUP = "tripchecklist";
	String KEY_SHOW_OPTIONAL_IN_PANEL = "showOptionalItemsInPanel";

	enum OnReadyBehavior
	{
		AUTO_CLOSE_ON_BANK_CLOSE("On bank close"),
		MANUAL_ONLY("Manual button only"),
		AUTO_CLOSE_IMMEDIATELY("Immediately when ready");

		private final String label;

		OnReadyBehavior(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigSection(
		name = "Bank Highlighting",
		description = "Highlight missing checklist items inside the open bank interface",
		position = 0
	)
	String bankSection = "bankSection";

	@ConfigSection(
		name = "HUD Overlay",
		description = "Compact on-screen readiness summary",
		position = 1
	)
	String hudSection = "hudSection";

	@ConfigSection(
		name = "Capture & Panel",
		description = "Loadout snapshot and sidebar display behavior",
		position = 2
	)
	String behaviorSection = "behaviorSection";

	@ConfigItem(
		keyName = "highlightBankItems",
		name = "Highlight missing items in bank",
		description = "Outline missing required items (and matching item groups) inside your open bank",
		section = bankSection,
		position = 0
	)
	default boolean highlightBankItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightOptionalBankItems",
		name = "Highlight optional items in bank",
		description = "Also outline unsatisfied optional checklist items in the open bank",
		section = bankSection,
		position = 1
	)
	default boolean highlightOptionalBankItems()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showBankMissingQuantity",
		name = "Show missing quantity badge",
		description = "Draw a compact -N badge on highlighted bank items showing how many are still needed",
		section = bankSection,
		position = 2
	)
	default boolean showBankMissingQuantity()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankRequiredColor",
		name = "Required item highlight",
		description = "Highlight color for missing required items in the bank",
		section = bankSection,
		position = 3
	)
	default Color bankRequiredColor()
	{
		return new Color(240, 180, 41);
	}

	@ConfigItem(
		keyName = "bankOptionalColor",
		name = "Optional item highlight",
		description = "Highlight color for missing optional items in the bank",
		section = bankSection,
		position = 4
	)
	default Color bankOptionalColor()
	{
		return new Color(88, 166, 255);
	}

	@ConfigItem(
		keyName = "highlightBestOwnedOnly",
		name = "Highlight only best usable item in bank",
		description = "For item groups, highlight only your highest-tier usable item owned in bank instead of lower-tier duplicates",
		section = bankSection,
		position = 5
	)
	default boolean highlightBestOwnedOnly()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showHudOverlay",
		name = "Show readiness HUD",
		description = "Display a compact on-screen HUD for the active checklist",
		section = hudSection,
		position = 0
	)
	default boolean showHudOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hudOnlyAtBank",
		name = "Show HUD only while bank is open",
		description = "Hide the on-screen HUD when the bank interface is closed",
		section = hudSection,
		position = 1
	)
	default boolean hudOnlyAtBank()
	{
		return false;
	}

	@ConfigItem(
		keyName = "autoHideHudWhenReady",
		name = "Auto-hide HUD when ready",
		description = "Hide the HUD once all required items and conditions are satisfied",
		section = hudSection,
		position = 2
	)
	default boolean autoHideHudWhenReady()
	{
		return false;
	}

	@Range(min = 3, max = 15)
	@ConfigItem(
		keyName = "hudMaxMissingRows",
		name = "Max missing rows in HUD",
		description = "Maximum number of missing items listed in the HUD before summarizing remaining items",
		section = hudSection,
		position = 3
	)
	default int hudMaxMissingRows()
	{
		return 8;
	}

	@ConfigItem(
		keyName = "collapseSmartGroupsOnCapture",
		name = "Smart-group captured items",
		description = "Automatically map captured potions, charged teleport jewelry, and tools to flexible item groups",
		section = behaviorSection,
		position = 0
	)
	default boolean collapseSmartGroupsOnCapture()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showOptionalItemsInPanel",
		name = "Show optional items in sidebar",
		description = "Display optional items inside the active checklist view",
		section = behaviorSection,
		position = 1
	)
	default boolean showOptionalItemsInPanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "onReadyBehavior",
		name = "Stop tracking when ready",
		description = "Choose whether tracking stops automatically when you close the bank while ready, immediately on becoming ready, or only via the sidebar button",
		section = behaviorSection,
		position = 2
	)
	default OnReadyBehavior onReadyBehavior()
	{
		return OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE;
	}
}
