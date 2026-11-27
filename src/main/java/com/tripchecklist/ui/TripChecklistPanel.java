package com.tripchecklist.ui;

import com.tripchecklist.TripChecklistConfig;
import com.tripchecklist.TripChecklistPlugin;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.TripChecklist;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ConditionCheck;
import com.tripchecklist.logic.ChecklistEvaluator.ItemEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ItemStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.AsyncBufferedImage;

public class TripChecklistPanel extends PluginPanel
{
	private static final String KEY_CATEGORY_FILTER = "selectedCategoryFilter";

	private static final Color READY_GREEN = new Color(46, 196, 118);
	private static final Color READY_BG = new Color(25, 62, 45);
	private static final Color WARN_GOLD = new Color(235, 180, 48);
	private static final Color WARN_BG = new Color(64, 52, 24);
	private static final Color MISSING_RED = new Color(232, 92, 92);
	private static final Color MISSING_BG = new Color(68, 30, 32);
	private static final Color BANK_BLUE = new Color(110, 186, 255);
	private static final Color SURFACE_CARD = new Color(36, 39, 44);
	private static final Color SURFACE_ELEVATED = new Color(46, 51, 58);
	private static final Color BORDER_SUBTLE = new Color(58, 63, 71);
	private static final Color PILL_ACTIVE = new Color(42, 138, 96);

	private static final Icon CHECK_ICON = new StatusDotIcon(READY_GREEN, true);
	private static final Icon CROSS_ICON = new StatusDotIcon(MISSING_RED, false);

	private final TripChecklistPlugin plugin;
	private final TripChecklistConfig config;
	private final ConfigManager configManager;
	private final ItemManager itemManager;

	@Nullable
	private ChecklistCategory categoryFilter;
	private boolean updatingCombo;

	private final JLabel accountStatusLabel = new JLabel("Logged out");
	private final Map<String, JButton> categoryButtons = new LinkedHashMap<>();
	private final JComboBox<TripChecklist> checklistCombo = new JComboBox<>();
	private final ViewportWidthPanel bodyPanel = new ViewportWidthPanel();

	public TripChecklistPanel(
		TripChecklistPlugin plugin,
		TripChecklistConfig config,
		ConfigManager configManager,
		ItemManager itemManager)
	{
		super(false);
		this.plugin = plugin;
		this.config = config;
		this.configManager = configManager;
		this.itemManager = itemManager;

		loadCategoryFilter();
		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel header = buildTopControls();
		add(header, BorderLayout.NORTH);

		bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
		bodyPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		bodyPanel.setBorder(new EmptyBorder(6, 8, 12, 8));

		JScrollPane scroll = new JScrollPane(bodyPanel);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);

		refresh();
	}

	private JPanel buildTopControls()
	{
		JPanel top = new JPanel();
		top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
		top.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		top.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
			new EmptyBorder(8, 8, 8, 8)
		));

		JPanel titleRow = new JPanel(new BorderLayout(4, 0));
		titleRow.setOpaque(false);
		titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Trip Checklist");
		title.setForeground(Color.WHITE);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
		titleRow.add(title, BorderLayout.WEST);

		accountStatusLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		accountStatusLabel.setFont(accountStatusLabel.getFont().deriveFont(10.5f));
		accountStatusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		titleRow.add(accountStatusLabel, BorderLayout.EAST);
		top.add(titleRow);
		top.add(Box.createVerticalStrut(7));

		JPanel quickActions = new JPanel(new GridLayout(1, 3, 4, 0));
		quickActions.setOpaque(false);
		quickActions.setAlignmentX(Component.LEFT_ALIGNMENT);
		quickActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

		JButton captureBtn = flatButton("Capture", PILL_ACTIVE);
		captureBtn.setToolTipText("Create a custom checklist from your current worn gear, inventory, rune pouch, and spellbook");
		captureBtn.addActionListener(e -> promptCaptureLoadout());

		JButton newBtn = flatButton("New", SURFACE_ELEVATED);
		newBtn.setToolTipText("Create a new empty custom checklist");
		newBtn.addActionListener(e -> openNewChecklistEditor());

		JButton importBtn = flatButton("Import", SURFACE_ELEVATED);
		importBtn.setToolTipText("Import a checklist from JSON");
		importBtn.addActionListener(e -> promptImportJson());

		quickActions.add(captureBtn);
		quickActions.add(newBtn);
		quickActions.add(importBtn);
		top.add(quickActions);
		top.add(Box.createVerticalStrut(7));

		JPanel filterGrid = new JPanel(new GridLayout(2, 4, 3, 3));
		filterGrid.setOpaque(false);
		filterGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
		filterGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

		addFilterPill(filterGrid, "ALL", "All", null);
		addFilterPill(filterGrid, ChecklistCategory.CUSTOM.name(), "Custom", ChecklistCategory.CUSTOM);
		addFilterPill(filterGrid, ChecklistCategory.FARM_RUNS.name(), "Farm", ChecklistCategory.FARM_RUNS);
		addFilterPill(filterGrid, ChecklistCategory.BOSSING.name(), "Bossing", ChecklistCategory.BOSSING);
		addFilterPill(filterGrid, ChecklistCategory.SLAYER.name(), "Slayer", ChecklistCategory.SLAYER);
		addFilterPill(filterGrid, ChecklistCategory.CLUES.name(), "Clues", ChecklistCategory.CLUES);
		addFilterPill(filterGrid, ChecklistCategory.SKILLING.name(), "Skilling", ChecklistCategory.SKILLING);

		JButton clearPill = flatButton("Off", SURFACE_CARD);
		clearPill.setToolTipText("Deselect active checklist and clear overlays");
		clearPill.addActionListener(e -> plugin.clearActiveChecklist());
		filterGrid.add(clearPill);

		top.add(filterGrid);
		top.add(Box.createVerticalStrut(7));

		checklistCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
		checklistCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		checklistCombo.setRenderer(new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus)
			{
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value == null)
				{
					setText("-- Select a Trip Checklist --");
					setForeground(ColorScheme.LIGHT_GRAY_COLOR);
				}
				else if (value instanceof TripChecklist)
				{
					TripChecklist c = (TripChecklist) value;
					String prefix = c.isBuiltIn() ? "" : "[Custom] ";
					setText(prefix + c.getName());
				}
				return this;
			}
		});
		checklistCombo.addActionListener(e ->
		{
			if (updatingCombo)
			{
				return;
			}
			TripChecklist selected = (TripChecklist) checklistCombo.getSelectedItem();
			plugin.selectChecklist(selected != null ? selected.getId() : null);
		});
		top.add(checklistCombo);

		return top;
	}

	private void addFilterPill(JPanel parent, String key, String label, @Nullable ChecklistCategory category)
	{
		JButton btn = flatButton(label, SURFACE_ELEVATED);
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 10f));
		btn.setBorder(new EmptyBorder(4, 2, 4, 2));
		btn.addActionListener(e ->
		{
			categoryFilter = category;
			persistCategoryFilter();
			refresh();
		});
		categoryButtons.put(key, btn);
		parent.add(btn);
	}

	public void refresh()
	{
		updateHeaderStatus();
		updateCategoryPillStyles();
		rebuildChecklistCombo();
		rebuildBody();
	}

	private void updateHeaderStatus()
	{
		PlayerLoadoutSnapshot snap = plugin.getLatestSnapshot();
		if (snap == null || !snap.isLoggedIn())
		{
			accountStatusLabel.setText("Logged out");
			accountStatusLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			return;
		}
		StringBuilder sb = new StringBuilder();
		sb.append(snap.isMembersWorld() ? "P2P" : "F2P");
		String ironman = snap.getAccountTypeShortLabel();
		if (!ironman.isEmpty())
		{
			sb.append(" ").append(ironman);
		}
		sb.append(" | ").append(snap.getActiveSpellbook().getDisplayName());
		if (snap.isBankOpen())
		{
			sb.append(" | Bank");
		}
		accountStatusLabel.setText(sb.toString());
		accountStatusLabel.setForeground(snap.isBankOpen() ? BANK_BLUE : ColorScheme.LIGHT_GRAY_COLOR);
	}

	private void updateCategoryPillStyles()
	{
		String activeKey = categoryFilter == null ? "ALL" : categoryFilter.name();
		for (Map.Entry<String, JButton> entry : categoryButtons.entrySet())
		{
			boolean selected = activeKey.equals(entry.getKey());
			JButton btn = entry.getValue();
			btn.setBackground(selected ? PILL_ACTIVE : SURFACE_ELEVATED);
			btn.setForeground(selected ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR);
		}
	}

	private void rebuildChecklistCombo()
	{
		updatingCombo = true;
		try
		{
			checklistCombo.removeAllItems();
			checklistCombo.addItem(null);

			String activeId = plugin.getActiveChecklistId();
			TripChecklist toSelect = null;

			List<TripChecklist> all = plugin.getAllChecklists();
			for (TripChecklist c : all)
			{
				boolean matchesCategory = categoryFilter == null
					|| (categoryFilter == ChecklistCategory.CUSTOM ? !c.isBuiltIn() : c.getCategory() == categoryFilter);
				if (matchesCategory || (activeId != null && activeId.equals(c.getId())))
				{
					checklistCombo.addItem(c);
					if (activeId != null && activeId.equals(c.getId()))
					{
						toSelect = c;
					}
				}
			}
			checklistCombo.setSelectedItem(toSelect);
		}
		finally
		{
			updatingCombo = false;
		}
	}

	private void rebuildBody()
	{
		bodyPanel.removeAll();
		ChecklistEvaluation eval = plugin.getActiveEvaluation();
		if (eval == null)
		{
			bodyPanel.add(buildEmptyPickerCard());
		}
		else
		{
			bodyPanel.add(buildActiveSummaryCard(eval));
			bodyPanel.add(Box.createVerticalStrut(6));

			if (!eval.getConditions().isEmpty())
			{
				bodyPanel.add(buildConditionsCard(eval));
				bodyPanel.add(Box.createVerticalStrut(6));
			}

			bodyPanel.add(buildItemsSection(eval));

			String notes = eval.getChecklist().getNotes();
			if (notes != null && !notes.trim().isEmpty())
			{
				bodyPanel.add(Box.createVerticalStrut(6));
				bodyPanel.add(buildNotesCard(notes.trim()));
			}
		}
		bodyPanel.revalidate();
		bodyPanel.repaint();
	}

	private JPanel buildEmptyPickerCard()
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(SURFACE_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(10, 10, 10, 10)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Select or Capture a Trip");
		title.setForeground(Color.WHITE);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 12.5f));
		title.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(title);
		card.add(Box.createVerticalStrut(5));

		JTextArea desc = wrappingText(
			"Pick a checklist from the dropdown above, click a quick preset below, or click Capture to turn your current gear, inventory, rune pouch, and spellbook into a reusable checklist.",
			ColorScheme.LIGHT_GRAY_COLOR,
			11f
		);
		card.add(desc);
		card.add(Box.createVerticalStrut(8));

		List<TripChecklist> visible = new ArrayList<>();
		for (TripChecklist c : plugin.getAllChecklists())
		{
			boolean matches = categoryFilter == null
				|| (categoryFilter == ChecklistCategory.CUSTOM ? !c.isBuiltIn() : c.getCategory() == categoryFilter);
			if (matches)
			{
				visible.add(c);
			}
		}

		if (visible.isEmpty())
		{
			card.add(wrappingText("No custom checklists saved yet. Click Capture or New to create one.", WARN_GOLD, 11f));
		}
		else
		{
			for (TripChecklist checklist : visible)
			{
				card.add(buildQuickPickRow(checklist));
				card.add(Box.createVerticalStrut(4));
			}
		}

		return card;
	}

	private JButton buildQuickPickRow(TripChecklist checklist)
	{
		JButton btn = new JButton();
		btn.setLayout(new BorderLayout(6, 0));
		btn.setBackground(SURFACE_ELEVATED);
		btn.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(6, 8, 6, 8)
		));
		btn.setFocusPainted(false);
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setAlignmentX(Component.LEFT_ALIGNMENT);
		btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

		JLabel name = new JLabel(checklist.getName());
		name.setForeground(Color.WHITE);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 11.5f));
		btn.add(name, BorderLayout.CENTER);

		int itemCount = checklist.getItems() != null ? checklist.getItems().size() : 0;
		String tagText = (checklist.isBuiltIn() ? checklist.getCategory().getDisplayName() : "Custom") + " (" + itemCount + ")";
		JLabel tag = new JLabel(tagText);
		tag.setForeground(checklist.isBuiltIn() ? ColorScheme.LIGHT_GRAY_COLOR : WARN_GOLD);
		tag.setFont(tag.getFont().deriveFont(10f));
		btn.add(tag, BorderLayout.EAST);

		btn.addActionListener(e -> plugin.selectChecklist(checklist.getId()));
		return btn;
	}

	private JPanel buildActiveSummaryCard(ChecklistEvaluation eval)
	{
		TripChecklist checklist = eval.getChecklist();
		boolean ready = eval.isReady();
		Color accent = !eval.isLoggedIn() ? ColorScheme.LIGHT_GRAY_COLOR : (ready ? READY_GREEN : WARN_GOLD);
		Color bg = !eval.isLoggedIn() ? SURFACE_CARD : (ready ? READY_BG : WARN_BG);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(bg);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(accent),
			new EmptyBorder(8, 9, 8, 9)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel topRow = new JPanel(new BorderLayout(6, 0));
		topRow.setOpaque(false);
		topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel name = new JLabel(checklist.getName());
		name.setForeground(Color.WHITE);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 12.5f));
		topRow.add(name, BorderLayout.CENTER);

		String badgeText = !eval.isLoggedIn()
			? "LOGGED OUT"
			: (ready ? "READY" : ("MISSING " + eval.getMissingRequiredTotal()));
		JLabel badge = new JLabel(badgeText);
		badge.setForeground(ready ? READY_GREEN : (eval.isLoggedIn() ? MISSING_RED : ColorScheme.LIGHT_GRAY_COLOR));
		badge.setFont(badge.getFont().deriveFont(Font.BOLD, 10.5f));
		topRow.add(badge, BorderLayout.EAST);
		card.add(topRow);
		card.add(Box.createVerticalStrut(5));

		int total = Math.max(1, eval.getRequiredTotal() + eval.getConditionsTotal());
		int done = eval.getRequiredSatisfied() + eval.getConditionsSatisfied();
		double ratio = eval.isLoggedIn() ? ((double) done / total) : 0.0;
		card.add(new ProgressStrip(ratio, ready ? READY_GREEN : WARN_GOLD));
		card.add(Box.createVerticalStrut(5));

		String countsText = "Required: " + eval.getRequiredSatisfied() + "/" + eval.getRequiredTotal()
			+ (eval.getConditionsTotal() > 0 ? ("  |  Checks: " + eval.getConditionsSatisfied() + "/" + eval.getConditionsTotal()) : "");
		JLabel countsLbl = new JLabel(countsText);
		countsLbl.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		countsLbl.setFont(countsLbl.getFont().deriveFont(10.5f));
		countsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(countsLbl);
		card.add(Box.createVerticalStrut(7));

		JPanel actions = new JPanel(new GridLayout(1, checklist.isBuiltIn() ? 3 : 4, 4, 0));
		actions.setOpaque(false);
		actions.setAlignmentX(Component.LEFT_ALIGNMENT);
		actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

		JButton deselectBtn = flatButton("Deselect", SURFACE_ELEVATED);
		deselectBtn.addActionListener(e -> plugin.clearActiveChecklist());
		actions.add(deselectBtn);

		if (checklist.isBuiltIn())
		{
			JButton customizeBtn = flatButton("Customize", PILL_ACTIVE);
			customizeBtn.setToolTipText("Duplicate this preset as an editable custom checklist");
			customizeBtn.addActionListener(e ->
			{
				TripChecklist copy = checklist.copyAsCustom(
					"custom-" + UUID.randomUUID().toString().substring(0, 8),
					checklist.getName() + " (Custom)"
				);
				openEditor(copy);
			});
			actions.add(customizeBtn);
		}
		else
		{
			JButton editBtn = flatButton("Edit", PILL_ACTIVE);
			editBtn.addActionListener(e -> openEditor(checklist));
			actions.add(editBtn);

			JButton delBtn = flatButton("Delete", new Color(150, 52, 56));
			delBtn.addActionListener(e ->
			{
				int confirm = JOptionPane.showConfirmDialog(
					this,
					"Delete custom checklist \"" + checklist.getName() + "\"?",
					"Delete Checklist",
					JOptionPane.YES_NO_OPTION
				);
				if (confirm == JOptionPane.YES_OPTION)
				{
					plugin.deleteCustomChecklist(checklist.getId());
				}
			});
			actions.add(delBtn);
		}

		JButton copyBtn = flatButton("Copy", SURFACE_ELEVATED);
		copyBtn.setToolTipText("Copy checklist JSON to clipboard");
		copyBtn.addActionListener(e -> copyJsonToClipboard(checklist));
		actions.add(copyBtn);

		card.add(actions);
		return card;
	}

	private JPanel buildConditionsCard(ChecklistEvaluation eval)
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(SURFACE_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(7, 8, 7, 8)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel header = new JLabel("Pre-Trip Checks");
		header.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		header.setFont(header.getFont().deriveFont(Font.BOLD, 10.5f));
		header.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(header);
		card.add(Box.createVerticalStrut(4));

		for (ConditionCheck cond : eval.getConditions())
		{
			JPanel row = new JPanel(new BorderLayout(6, 0));
			row.setOpaque(false);
			row.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel left = new JLabel(cond.getLabel(), cond.isSatisfied() ? CHECK_ICON : CROSS_ICON, SwingConstants.LEFT);
			left.setForeground(Color.WHITE);
			left.setFont(left.getFont().deriveFont(11f));
			row.add(left, BorderLayout.WEST);

			String rightText = cond.isSatisfied()
				? cond.getCurrentValue()
				: (cond.getCurrentValue() + " / " + cond.getExpectedValue());
			JLabel right = new JLabel(rightText);
			right.setForeground(cond.isSatisfied() ? READY_GREEN : MISSING_RED);
			right.setFont(right.getFont().deriveFont(Font.BOLD, 10.5f));
			row.add(right, BorderLayout.EAST);

			card.add(row);
			card.add(Box.createVerticalStrut(3));
		}

		return card;
	}

	private JPanel buildItemsSection(ChecklistEvaluation eval)
	{
		JPanel container = new JPanel();
		container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
		container.setOpaque(false);
		container.setAlignmentX(Component.LEFT_ALIGNMENT);

		PlayerLoadoutSnapshot snap = plugin.getLatestSnapshot();
		boolean showOptional = config.showOptionalItemsInPanel();
		int hiddenOptional = 0;

		for (ItemEvaluation itemEval : eval.getItems())
		{
			if (itemEval.getItem().isOptional() && !showOptional)
			{
				hiddenOptional++;
				continue;
			}
			container.add(buildItemCard(itemEval, snap));
			container.add(Box.createVerticalStrut(4));
		}

		if (eval.getItems().isEmpty())
		{
			JLabel empty = new JLabel("No items in this checklist yet.");
			empty.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			empty.setBorder(new EmptyBorder(6, 4, 6, 4));
			container.add(empty);
		}
		else if (hiddenOptional > 0)
		{
			JLabel hidden = new JLabel(hiddenOptional + " optional item(s) hidden in plugin settings.");
			hidden.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			hidden.setFont(hidden.getFont().deriveFont(10f));
			hidden.setBorder(new EmptyBorder(2, 2, 2, 2));
			container.add(hidden);
		}

		return container;
	}

	private JPanel buildItemCard(ItemEvaluation itemEval, @Nullable PlayerLoadoutSnapshot snap)
	{
		ChecklistItem item = itemEval.getItem();
		ItemStatus status = itemEval.getStatus();

		Color borderColor;
		Color bgColor;
		Color qtyColor;
		switch (status)
		{
			case SATISFIED:
				borderColor = new Color(40, 118, 76);
				bgColor = SURFACE_CARD;
				qtyColor = READY_GREEN;
				break;
			case PARTIAL:
				borderColor = WARN_GOLD;
				bgColor = SURFACE_CARD;
				qtyColor = WARN_GOLD;
				break;
			case MISSING:
				borderColor = new Color(156, 62, 66);
				bgColor = MISSING_BG;
				qtyColor = MISSING_RED;
				break;
			case OPTIONAL_MISSING:
			default:
				borderColor = BORDER_SUBTLE;
				bgColor = SURFACE_CARD;
				qtyColor = ColorScheme.LIGHT_GRAY_COLOR;
				break;
		}

		JPanel card = new JPanel(new GridBagLayout());
		card.setBackground(bgColor);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(borderColor),
			new EmptyBorder(5, 6, 5, 7)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 0, 6);
		gbc.anchor = GridBagConstraints.WEST;

		JLabel iconLabel = new JLabel();
		iconLabel.setPreferredSize(new Dimension(28, 24));
		iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
		int iconId = itemEval.getRecommendedItemId() > 0 ? itemEval.getRecommendedItemId() : item.getDisplayIconId();
		if (iconId > 0)
		{
			AsyncBufferedImage img = itemManager.getImage(iconId);
			img.addTo(iconLabel);
		}
		gbc.gridx = 0;
		gbc.weightx = 0;
		card.add(iconLabel, gbc);

		JPanel mid = new JPanel();
		mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
		mid.setOpaque(false);

		JTextArea labelArea = wrappingText(item.getLabel(), Color.WHITE, 11.5f);
		labelArea.setFont(labelArea.getFont().deriveFont(Font.BOLD, 11.5f));
		mid.add(labelArea);

		String recName = item.resolveGroup() != null ? plugin.getCachedItemName(itemEval.getRecommendedItemId()) : null;
		boolean showBankCount = snap != null && snap.isLoggedIn() && !snap.isUltimateIronman()
			&& status != ItemStatus.SATISFIED && itemEval.getInBankCount() > 0;

		if (recName != null && !recName.isEmpty() && snap != null && snap.isLoggedIn())
		{
			boolean multiPieceOutfit = item.getScope() == com.tripchecklist.data.ItemSlotScope.EQUIPMENT && itemEval.getRequiredCount() > 1;
			boolean optionalNotOwnedInBank = status == ItemStatus.OPTIONAL_MISSING
				&& !snap.isUltimateIronman()
				&& !snap.getBankCounts().isEmpty()
				&& itemEval.getInBankCount() == 0;

			if (multiPieceOutfit)
			{
				if (status == ItemStatus.SATISFIED)
				{
					mid.add(wrappingText("Full set equipped", READY_GREEN, 10f));
				}
				else if (itemEval.getOwnedCount() > 0)
				{
					mid.add(wrappingText("Equipped " + itemEval.getOwnedCount() + "/" + itemEval.getRequiredCount(), WARN_GOLD, 10f));
				}
				else if (itemEval.isRecommendedFromBank())
				{
					mid.add(wrappingText("Pieces in bank: " + itemEval.getInBankCount(), BANK_BLUE, 10f));
				}
				else if (optionalNotOwnedInBank)
				{
					mid.add(wrappingText("Not in bank", ColorScheme.LIGHT_GRAY_COLOR, 10f));
				}
			}
			else if (optionalNotOwnedInBank)
			{
				JTextArea recArea = wrappingText("Not in bank (" + recName + ")", ColorScheme.LIGHT_GRAY_COLOR, 10f);
				mid.add(recArea);
			}
			else
			{
				String prefix;
				Color recColor;
				if (status == ItemStatus.SATISFIED)
				{
					prefix = "Using: ";
					recColor = READY_GREEN;
				}
				else if (itemEval.isRecommendedFromBank())
				{
					prefix = "Bank BiS: ";
					recColor = BANK_BLUE;
				}
				else
				{
					prefix = "BiS: ";
					recColor = WARN_GOLD;
				}
				JTextArea recArea = wrappingText(prefix + recName, recColor, 10f);
				mid.add(recArea);
			}
		}

		StringBuilder sub = new StringBuilder();
		sub.append(item.getScope() != null ? item.getScope().getDisplayName() : "Any");
		if (item.isCheckRunePouch())
		{
			sub.append(" + Pouch");
		}
		if (item.isOptional())
		{
			sub.append(" | Optional");
		}
		if (showBankCount)
		{
			sub.append(" | Bank: ").append(itemEval.getInBankCount());
		}

		JLabel subLbl = new JLabel(sub.toString());
		subLbl.setForeground(showBankCount ? BANK_BLUE : ColorScheme.LIGHT_GRAY_COLOR);
		subLbl.setFont(subLbl.getFont().deriveFont(10f));
		subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		mid.add(subLbl);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		card.add(mid, gbc);

		String statusText;
		if (itemEval.isSatisfiedByUnlimitedVariant())
		{
			statusText = "OK";
		}
		else if (status == ItemStatus.SATISFIED)
		{
			statusText = itemEval.getOwnedCount() + "/" + itemEval.getRequiredCount();
		}
		else if (status == ItemStatus.OPTIONAL_MISSING)
		{
			statusText = itemEval.getOwnedCount() > 0
				? (itemEval.getOwnedCount() + "/" + itemEval.getRequiredCount())
				: ("x" + itemEval.getRequiredCount());
		}
		else
		{
			statusText = itemEval.getOwnedCount() + "/" + itemEval.getRequiredCount();
		}

		JLabel rightLbl = new JLabel(statusText);
		rightLbl.setForeground(qtyColor);
		rightLbl.setFont(rightLbl.getFont().deriveFont(Font.BOLD, 11f));
		gbc.gridx = 2;
		gbc.weightx = 0;
		gbc.fill = GridBagConstraints.NONE;
		gbc.insets = new Insets(0, 4, 0, 0);
		gbc.anchor = GridBagConstraints.EAST;
		card.add(rightLbl, gbc);

		return card;
	}

	private JPanel buildNotesCard(String notes)
	{
		JPanel card = new JPanel(new BorderLayout());
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(7, 8, 7, 8)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(wrappingText(notes, ColorScheme.LIGHT_GRAY_COLOR, 10.5f), BorderLayout.CENTER);
		return card;
	}

	private void promptCaptureLoadout()
	{
		PlayerLoadoutSnapshot snap = plugin.getLatestSnapshot();
		if (snap == null || !snap.isLoggedIn())
		{
			JOptionPane.showMessageDialog(
				this,
				"Log in to OSRS first so Trip Checklist can read your worn gear, inventory, and spellbook.",
				"Not Logged In",
				JOptionPane.INFORMATION_MESSAGE
			);
			return;
		}

		JTextField nameInput = new JTextField("My Loadout");
		JComboBox<ChecklistCategory> catInput = new JComboBox<>(ChecklistCategory.values());
		catInput.setSelectedItem(ChecklistCategory.CUSTOM);

		JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
		form.add(new JLabel("Checklist Name:"));
		form.add(nameInput);
		form.add(new JLabel("Category:"));
		form.add(catInput);

		int result = JOptionPane.showConfirmDialog(
			this,
			form,
			"Capture Current Gear & Inventory",
			JOptionPane.OK_CANCEL_OPTION,
			JOptionPane.PLAIN_MESSAGE
		);
		if (result != JOptionPane.OK_OPTION)
		{
			return;
		}
		String name = nameInput.getText().trim();
		if (name.isEmpty())
		{
			return;
		}
		ChecklistCategory cat = (ChecklistCategory) catInput.getSelectedItem();
		plugin.captureCurrentLoadout(name, cat, captured ->
		{
			categoryFilter = null;
			persistCategoryFilter();
			refresh();
		});
	}

	private void openNewChecklistEditor()
	{
		TripChecklist blank = TripChecklist.builder()
			.id("custom-" + UUID.randomUUID().toString().substring(0, 8))
			.name("New Trip Checklist")
			.category(ChecklistCategory.CUSTOM)
			.builtIn(false)
			.build();
		openEditor(blank);
	}

	private void openEditor(TripChecklist checklist)
	{
		Window owner = SwingUtilities.getWindowAncestor(this);
		ChecklistEditorDialog dialog = new ChecklistEditorDialog(owner, plugin, checklist, saved ->
		{
			plugin.saveCustomChecklist(saved);
			refresh();
		});
		dialog.setVisible(true);
	}

	private void copyJsonToClipboard(TripChecklist checklist)
	{
		String json = plugin.exportChecklistJson(checklist);
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(json), null);
		JOptionPane.showMessageDialog(
			this,
			"Copied \"" + checklist.getName() + "\" JSON to clipboard.",
			"Checklist Copied",
			JOptionPane.INFORMATION_MESSAGE
		);
	}

	private void promptImportJson()
	{
		JTextArea jsonArea = new JTextArea(10, 32);
		jsonArea.setLineWrap(true);
		JScrollPane scroll = new JScrollPane(jsonArea);
		int result = JOptionPane.showConfirmDialog(
			this,
			scroll,
			"Paste Trip Checklist JSON",
			JOptionPane.OK_CANCEL_OPTION,
			JOptionPane.PLAIN_MESSAGE
		);
		if (result != JOptionPane.OK_OPTION)
		{
			return;
		}
		try
		{
			plugin.importChecklistJson(jsonArea.getText());
			categoryFilter = null;
			persistCategoryFilter();
			refresh();
		}
		catch (IllegalArgumentException ex)
		{
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Import Failed", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void loadCategoryFilter()
	{
		String saved = configManager.getConfiguration(TripChecklistConfig.GROUP, KEY_CATEGORY_FILTER);
		if (saved == null || saved.isEmpty() || "ALL".equals(saved))
		{
			categoryFilter = null;
			return;
		}
		try
		{
			categoryFilter = ChecklistCategory.valueOf(saved);
		}
		catch (IllegalArgumentException ex)
		{
			categoryFilter = null;
		}
	}

	private void persistCategoryFilter()
	{
		configManager.setConfiguration(
			TripChecklistConfig.GROUP,
			KEY_CATEGORY_FILTER,
			categoryFilter == null ? "ALL" : categoryFilter.name()
		);
	}

	private static JTextArea wrappingText(String text, Color color, float fontSize)
	{
		JTextArea area = new JTextArea(text);
		area.setWrapStyleWord(true);
		area.setLineWrap(true);
		area.setOpaque(false);
		area.setEditable(false);
		area.setFocusable(false);
		area.setForeground(color);
		area.setFont(area.getFont().deriveFont(fontSize));
		area.setBorder(BorderFactory.createEmptyBorder());
		area.setAlignmentX(Component.LEFT_ALIGNMENT);
		return area;
	}

	private static JButton flatButton(String text, Color bg)
	{
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setBorder(new EmptyBorder(4, 6, 4, 6));
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 10.5f));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private static final class ProgressStrip extends JPanel
	{
		private final double ratio;
		private final Color fillColor;

		ProgressStrip(double ratio, Color fillColor)
		{
			this.ratio = Math.max(0.0, Math.min(1.0, ratio));
			this.fillColor = fillColor;
			setOpaque(false);
			setPreferredSize(new Dimension(100, 5));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
			setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			int w = getWidth();
			int h = getHeight();
			g2.setColor(new Color(22, 25, 29));
			g2.fillRoundRect(0, 0, w, h, 3, 3);
			int fillW = (int) Math.round(w * ratio);
			if (fillW > 0)
			{
				g2.setColor(fillColor);
				g2.fillRoundRect(0, 0, fillW, h, 3, 3);
			}
		}
	}

	private static final class StatusDotIcon implements Icon
	{
		private final Color color;
		private final boolean check;

		StatusDotIcon(Color color, boolean check)
		{
			this.color = color;
			this.check = check;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			if (check)
			{
				g2.drawLine(x + 2, y + 6, x + 5, y + 9);
				g2.drawLine(x + 5, y + 9, x + 10, y + 3);
			}
			else
			{
				g2.drawLine(x + 2, y + 2, x + 9, y + 9);
				g2.drawLine(x + 9, y + 2, x + 2, y + 9);
			}
			g2.dispose();
		}

		@Override
		public int getIconWidth()
		{
			return 12;
		}

		@Override
		public int getIconHeight()
		{
			return 12;
		}
	}

	private static final class ViewportWidthPanel extends JPanel implements Scrollable
	{
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return Math.max(visibleRect.height - 16, 16);
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}
}
