package com.tripchecklist.overlay;

import com.tripchecklist.TripChecklistConfig;
import com.tripchecklist.TripChecklistPlugin;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ConditionCheck;
import com.tripchecklist.logic.ChecklistEvaluator.ItemEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ItemStatus;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

@Singleton
public class TripHudOverlay extends OverlayPanel
{
	private static final Color READY_GREEN = new Color(56, 214, 134);
	private static final Color WARN_GOLD = new Color(245, 194, 66);
	private static final Color MISSING_RED = new Color(239, 98, 98);
	private static final Color BANK_HINT_BLUE = new Color(120, 196, 255);
	private static final Color MUTED_TEXT = new Color(175, 185, 195);

	private final TripChecklistPlugin plugin;
	private final TripChecklistConfig config;
	private Dimension cachedPreferredSize;

	@Inject
	public TripHudOverlay(TripChecklistPlugin plugin, TripChecklistConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, "Deselect", "Trip Checklist", e -> plugin.clearActiveChecklist());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showHudOverlay())
		{
			return null;
		}
		ChecklistEvaluation eval = plugin.getActiveEvaluation();
		PlayerLoadoutSnapshot snapshot = plugin.getLatestSnapshot();
		if (eval == null || snapshot == null || !snapshot.isLoggedIn())
		{
			return null;
		}
		if (config.hudOnlyAtBank() && !snapshot.isBankOpen())
		{
			return null;
		}
		if (config.autoHideHudWhenReady() && eval.isReady())
		{
			return null;
		}

		FontMetrics fm = graphics.getFontMetrics();
		int maxWidth = Math.max(175, fm.stringWidth(eval.getChecklist().getName()) + 24);

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(eval.getChecklist().getName())
			.color(eval.isReady() ? READY_GREEN : WARN_GOLD)
			.build());

		String statusRight = eval.isReady()
			? "READY"
			: ("Missing " + eval.getMissingRequiredTotal());
		maxWidth = addRow(fm, maxWidth, "Status", statusRight, Color.WHITE, eval.isReady() ? READY_GREEN : MISSING_RED);

		String itemsRight = eval.getRequiredSatisfied() + " / " + eval.getRequiredTotal();
		maxWidth = addRow(fm, maxWidth, "Required", itemsRight, MUTED_TEXT, eval.getRequiredSatisfied() == eval.getRequiredTotal() ? READY_GREEN : WARN_GOLD);

		if (eval.isReady()
			&& snapshot.isBankOpen()
			&& config.onReadyBehavior() == TripChecklistConfig.OnReadyBehavior.AUTO_CLOSE_ON_BANK_CLOSE)
		{
			maxWidth = addRow(fm, maxWidth, "Close bank to finish", "", MUTED_TEXT, MUTED_TEXT);
		}

		for (ConditionCheck cond : eval.getConditions())
		{
			if (!cond.isSatisfied())
			{
				String right = "Charge Warning".equals(cond.getLabel())
					? truncate(cond.getCurrentValue(), 24)
					: (cond.getCurrentValue() + " (" + cond.getExpectedValue() + ")");
				maxWidth = addRow(fm, maxWidth, cond.getLabel(), right, WARN_GOLD, MISSING_RED);
			}
		}

		if (eval.getRemindersTotal() > 0 && eval.getRemindersChecked() < eval.getRemindersTotal())
		{
			String remRight = eval.getRemindersChecked() + " / " + eval.getRemindersTotal();
			maxWidth = addRow(fm, maxWidth, "Reminders", remRight, WARN_GOLD, MISSING_RED);
		}

		int shown = 0;
		int hiddenMissing = 0;
		int limit = config.hudMaxMissingRows();
		for (ItemEvaluation itemEval : eval.getItemsSortedMissingFirst())
		{
			if (itemEval.getItem().isOptional() || itemEval.isSatisfied())
			{
				continue;
			}
			if (shown < limit)
			{
				String displayName = itemEval.getItem().getLabel();
				if (itemEval.getRequiredCount() == 1 && itemEval.getItem().resolveGroup() != null)
				{
					String resolved = plugin.getCachedItemName(itemEval.getRecommendedItemId());
					if (resolved != null && !resolved.isEmpty())
					{
						displayName = resolved;
					}
				}
				String left = truncate(displayName, 22);
				int missing = itemEval.getMissingCount();
				boolean hasInBank = !snapshot.isUltimateIronman() && itemEval.getInBankCount() > 0;
				String right = "-" + missing + (hasInBank ? " (bank)" : "");
				Color rightColor = hasInBank
					? BANK_HINT_BLUE
					: (itemEval.getStatus() == ItemStatus.PARTIAL ? WARN_GOLD : MISSING_RED);
				maxWidth = addRow(fm, maxWidth, left, right, Color.WHITE, rightColor);
				shown++;
			}
			else
			{
				hiddenMissing++;
			}
		}

		if (hiddenMissing > 0)
		{
			maxWidth = addRow(fm, maxWidth, "... and " + hiddenMissing + " more", "", MUTED_TEXT, MUTED_TEXT);
		}

		int targetWidth = Math.min(maxWidth, 320);
		if (cachedPreferredSize == null || cachedPreferredSize.width != targetWidth)
		{
			cachedPreferredSize = new Dimension(targetWidth, 0);
		}
		panelComponent.setPreferredSize(cachedPreferredSize);
		return super.render(graphics);
	}

	private int addRow(FontMetrics fm, int currentMaxWidth, String left, String right, Color leftColor, Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left)
			.leftColor(leftColor)
			.right(right)
			.rightColor(rightColor)
			.build());
		int needed = fm.stringWidth(left) + fm.stringWidth(right) + 32;
		return Math.max(currentMaxWidth, needed);
	}

	private static String truncate(String text, int maxLen)
	{
		if (text == null || text.length() <= maxLen)
		{
			return text != null ? text : "";
		}
		return text.substring(0, maxLen - 1) + "\u2026";
	}
}
