package com.tripchecklist.overlay;

import com.tripchecklist.TripChecklistConfig;
import com.tripchecklist.TripChecklistPlugin;
import com.tripchecklist.logic.ChecklistEvaluator.BankHighlightHint;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ItemComposition;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

@Singleton
public class BankChecklistOverlay extends WidgetItemOverlay
{
	private static final Stroke BORDER_STROKE = new BasicStroke(1.5f);
	private static final Color SHADOW_COLOR = new Color(0, 0, 0, 210);

	private final TripChecklistPlugin plugin;
	private final TripChecklistConfig config;
	private final ItemManager itemManager;

	private Color cachedReqBase;
	private Color cachedReqFill;
	private Color cachedOptBase;
	private Color cachedOptFill;

	@Inject
	public BankChecklistOverlay(
		TripChecklistPlugin plugin,
		TripChecklistConfig config,
		ItemManager itemManager)
	{
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		showOnBank();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (!config.highlightBankItems() || itemId <= 0 || widgetItem.getQuantity() <= 0
			|| widgetItem.getQuantity() == Integer.MAX_VALUE)
		{
			return;
		}
		Widget widget = widgetItem.getWidget();
		if (widget != null && widget.getOpacity() != 0)
		{
			return;
		}
		ItemComposition comp = itemManager.getItemComposition(itemId);
		if (comp != null && comp.getPlaceholderTemplateId() != -1)
		{
			return;
		}
		ChecklistEvaluation eval = plugin.getActiveEvaluation();
		if (eval == null || !eval.isLoggedIn() || eval.getBankHighlightsByItemId().isEmpty())
		{
			return;
		}

		int canonicalId = itemManager.canonicalize(itemId);
		BankHighlightHint hint = eval.getBankHighlight(canonicalId);
		if (hint == null)
		{
			return;
		}
		if (hint.isOptional() && !config.highlightOptionalBankItems())
		{
			return;
		}

		Rectangle bounds = widgetItem.getCanvasBounds();
		if (bounds == null || bounds.width <= 2 || bounds.height <= 2)
		{
			return;
		}

		Color borderColor = hint.isOptional() ? config.bankOptionalColor() : config.bankRequiredColor();
		Color fillColor = hint.isOptional() ? getOptionalFill(borderColor) : getRequiredFill(borderColor);

		Stroke prevStroke = graphics.getStroke();
		graphics.setColor(fillColor);
		graphics.fillRoundRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, 4, 4);

		graphics.setStroke(BORDER_STROKE);
		graphics.setColor(borderColor);
		graphics.drawRoundRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, 4, 4);
		graphics.setStroke(prevStroke);

		if (config.showBankMissingQuantity() && hint.getMissingCount() > 0)
		{
			String badge = "-" + formatCompactQty(hint.getMissingCount());
			Font prevFont = graphics.getFont();
			Font smallFont = FontManager.getRunescapeSmallFont();
			graphics.setFont(smallFont);
			FontMetrics fm = graphics.getFontMetrics();
			int textW = fm.stringWidth(badge);
			int textX = bounds.x + bounds.width - textW - 2;
			int textY = bounds.y + bounds.height - 2;

			graphics.setColor(SHADOW_COLOR);
			graphics.drawString(badge, textX + 1, textY + 1);
			graphics.setColor(borderColor);
			graphics.drawString(badge, textX, textY);
			graphics.setFont(prevFont);
		}
	}

	private Color getRequiredFill(Color base)
	{
		if (!base.equals(cachedReqBase))
		{
			cachedReqBase = base;
			cachedReqFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), 42);
		}
		return cachedReqFill;
	}

	private Color getOptionalFill(Color base)
	{
		if (!base.equals(cachedOptBase))
		{
			cachedOptBase = base;
			cachedOptFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), 34);
		}
		return cachedOptFill;
	}

	private static String formatCompactQty(int count)
	{
		if (count >= 10000)
		{
			return (count / 1000) + "k";
		}
		return Integer.toString(count);
	}
}
