package com.tripchecklist.ui;

import com.tripchecklist.TripChecklistConfig;
import com.tripchecklist.TripChecklistPlugin;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.TripChecklist;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ConditionCheck;
import com.tripchecklist.logic.ChecklistEvaluator.ItemEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ItemStatus;
import com.tripchecklist.logic.ChecklistEvaluator.ReminderCheck;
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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.AsyncBufferedImage;

public class TripChecklistPanel extends PluginPanel
{
	private static final String KEY_CATEGORY_FILTER = "selectedCategoryFilter";
	private static final String KEY_MISSING_ONLY = "showMissingOnlyFilter";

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
	private static final Color PROGRESS_TRACK = new Color(22, 25, 29);

	private static final Icon CHECK_ICON = new StatusDotIcon(READY_GREEN, true);
	private static final Icon CROSS_ICON = new StatusDotIcon(MISSING_RED, false);
	private static final Icon BOX_EMPTY_ICON = new CheckboxGlyphIcon(false, ColorScheme.LIGHT_GRAY_COLOR);
	private static final Icon BOX_CHECKED_ICON = new CheckboxGlyphIcon(true, READY_GREEN);
	private static final Icon STAR_FILLED = new StarIcon(true, WARN_GOLD);
	private static final Icon STAR_OUTLINE = new StarIcon(false, ColorScheme.LIGHT_GRAY_COLOR);

	private final TripChecklistPlugin plugin;
	private final TripChecklistConfig config;
	private final ConfigManager configManager;
	private final ItemManager itemManager;

	@Nullable
	private ChecklistCategory categoryFilter;
	private boolean missingOnlyFilter;
	private boolean updatingCombo;

	private final JLabel accountStatusLabel = new JLabel("Logged out");
	private final JLabel toastLabel = new JLabel(" ");
	private final Timer toastClearTimer;
	private final Map<String, JButton> categoryButtons = new LinkedHashMap<>();
	private final JComboBox<TripChecklist> checklistCombo = new JComboBox<>();
	private JButton missingOnlyPill;
	private JButton showOptionalPill;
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

		this.toastClearTimer = new Timer(2200, e ->
		{
			toastLabel.setText("");
			toastLabel.setVisible(false);
		});
		this.toastClearTimer.setRepeats(false);

		loadPersistedUiFilters();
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
			new EmptyBorder(8, 8, 6, 8)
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
		top.add(Box.createVerticalStrut(6));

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
		addFilterPill(filterGrid, ChecklistCategory.MINIGAMES.name(), "Minigame", ChecklistCategory.MINIGAMES);

		top.add(filterGrid);
		top.add(Box.createVerticalStrut(6));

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
					String star = plugin.isFavorite(c.getId()) ? "* " : "";
					String prefix = c.isBuiltIn() ? "" : "[Custom] ";
					setText(star + prefix + c.getName());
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
		top.add(Box.createVerticalStrut(5));

		JPanel viewPills = new JPanel(new GridLayout(1, 2, 4, 0));
		viewPills.setOpaque(false);
		viewPills.setAlignmentX(Component.LEFT_ALIGNMENT);
		viewPills.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

		missingOnlyPill = flatButton("Missing Only", SURFACE_ELEVATED);
		missingOnlyPill.setFont(missingOnlyPill.getFont().deriveFont(Font.BOLD, 10f));
		missingOnlyPill.setToolTipText("Hide satisfied green items so only missing items remain");
		missingOnlyPill.addActionListener(e ->
		{
			missingOnlyFilter = !missingOnlyFilter;
			configManager.setConfiguration(TripChecklistConfig.GROUP, KEY_MISSING_ONLY, Boolean.toString(missingOnlyFilter));
			refresh();
		});

		showOptionalPill = flatButton("Optional", SURFACE_ELEVATED);
		showOptionalPill.setFont(showOptionalPill.getFont().deriveFont(Font.BOLD, 10f));
		showOptionalPill.setToolTipText("Toggle optional items in the active checklist view");
		showOptionalPill.addActionListener(e ->
		{
			boolean next = !config.showOptionalItemsInPanel();
			configManager.setConfiguration(TripChecklistConfig.GROUP, TripChecklistConfig.KEY_SHOW_OPTIONAL_IN_PANEL, next);
		});

		viewPills.add(missingOnlyPill);
		viewPills.add(showOptionalPill);
		top.add(viewPills);

		toastLabel.setForeground(BANK_BLUE);
		toastLabel.setFont(toastLabel.getFont().deriveFont(Font.BOLD, 10f));
		toastLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		toastLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
		toastLabel.setVisible(false);
		top.add(toastLabel);

		return top;
	}

	public void dispose()
	{
		toastClearTimer.stop();
	}

	private void addFilterPill(JPanel parent, String key, String label, @Nullable ChecklistCategory category)
	{
		JButton btn = flatButton(label, SURFACE_ELEVATED);
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 9.8f));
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
		updateViewPillStyles();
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

	private void updateViewPillStyles()
	{
		missingOnlyPill.setBackground(missingOnlyFilter ? WARN_GOLD : SURFACE_ELEVATED);
		missingOnlyPill.setForeground(missingOnlyFilter ? Color.BLACK : ColorScheme.LIGHT_GRAY_COLOR);

		boolean showOpt = config.showOptionalItemsInPanel();
		showOptionalPill.setBackground(showOpt ? PILL_ACTIVE : SURFACE_ELEVATED);
		showOptionalPill.setForeground(showOpt ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR);
	}

	private void rebuildChecklistCombo()
	{
		updatingCombo = true;
		try
		{
			String activeId = plugin.getActiveChecklistId();
			TripChecklist toSelect = null;

			List<TripChecklist> all = plugin.getAllChecklists();
			List<TripChecklist> desired = new ArrayList<>(all.size() + 1);
			desired.add(null);
			for (TripChecklist c : all)
			{
				boolean matchesCategory = categoryFilter == null
					|| (categoryFilter == ChecklistCategory.CUSTOM ? !c.isBuiltIn() : c.getCategory() == categoryFilter);
				if (matchesCategory || (activeId != null && activeId.equals(c.getId())))
				{
					desired.add(c);
					if (activeId != null && activeId.equals(c.getId()))
					{
						toSelect = c;
					}
				}
			}

			boolean itemsChanged = desired.size() != checklistCombo.getItemCount();
			if (!itemsChanged)
			{
				for (int i = 0; i < desired.size(); i++)
				{
					TripChecklist want = desired.get(i);
					TripChecklist have = checklistCombo.getItemAt(i);
					String wantId = want != null ? want.getId() : null;
					String haveId = have != null ? have.getId() : null;
					if (!Objects.equals(wantId, haveId)
						|| (want != null && have != null && !Objects.equals(want.getName(), have.getName())))
					{
						itemsChanged = true;
						break;
					}
				}
			}

			if (itemsChanged)
			{
				checklistCombo.removeAllItems();
				for (TripChecklist c : desired)
				{
					checklistCombo.addItem(c);
				}
			}
			TripChecklist currentSelected = (TripChecklist) checklistCombo.getSelectedItem();
			String curId = currentSelected != null ? currentSelected.getId() : null;
			String nextId = toSelect != null ? toSelect.getId() : null;
			if (!Objects.equals(curId, nextId) || itemsChanged)
			{
				checklistCombo.setSelectedItem(toSelect);
			}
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

			if (!eval.getReminders().isEmpty())
			{
				bodyPanel.add(buildRemindersCard(eval));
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
			"Pick a checklist below, star favorites to pin daily runs to the top, or click Capture to turn your current gear, inventory, rune pouch, and spellbook into a custom checklist.",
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

	private JPanel buildQuickPickRow(TripChecklist checklist)
	{
		JPanel row = new JPanel(new BorderLayout(4, 0));
		row.setBackground(SURFACE_ELEVATED);
		row.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(plugin.isFavorite(checklist.getId()) ? WARN_GOLD : BORDER_SUBTLE),
			new EmptyBorder(4, 6, 4, 6)
		));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

		JButton starBtn = createStarButton(checklist.getId());
		row.add(starBtn, BorderLayout.WEST);

		JButton selectBtn = new JButton();
		selectBtn.setLayout(new BorderLayout(4, 0));
		selectBtn.setOpaque(false);
		selectBtn.setContentAreaFilled(false);
		selectBtn.setBorderPainted(false);
		selectBtn.setFocusPainted(false);
		selectBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JLabel name = new JLabel(checklist.getName());
		name.setForeground(Color.WHITE);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 11f));
		selectBtn.add(name, BorderLayout.CENTER);

		int itemCount = checklist.getItems() != null ? checklist.getItems().size() : 0;
		String tagText = (checklist.isBuiltIn() ? checklist.getCategory().getDisplayName() : "Custom") + " (" + itemCount + ")";
		JLabel tag = new JLabel(tagText);
		tag.setForeground(checklist.isBuiltIn() ? ColorScheme.LIGHT_GRAY_COLOR : WARN_GOLD);
		tag.setFont(tag.getFont().deriveFont(9.8f));
		selectBtn.add(tag, BorderLayout.EAST);

		selectBtn.addActionListener(e -> plugin.selectChecklist(checklist.getId()));
		row.add(selectBtn, BorderLayout.CENTER);

		return row;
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

		JPanel topRow = new JPanel(new BorderLayout(5, 0));
		topRow.setOpaque(false);
		topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		topRow.add(createStarButton(checklist.getId()), BorderLayout.WEST);

		JLabel name = new JLabel(checklist.getName());
		name.setForeground(Color.WHITE);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 12f));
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

		int total = Math.max(1, eval.getRequiredTotal() + eval.getConditionsTotal() + eval.getRemindersTotal());
		int done = eval.getRequiredSatisfied() + eval.getConditionsSatisfied() + eval.getRemindersChecked();
		double ratio = eval.isLoggedIn() ? ((double) done / total) : 0.0;
		card.add(new ProgressStrip(ratio, ready ? READY_GREEN : WARN_GOLD));
		card.add(Box.createVerticalStrut(5));

		StringBuilder counts = new StringBuilder();
		counts.append("Req: ").append(eval.getRequiredSatisfied()).append("/").append(eval.getRequiredTotal());
		if (eval.getConditionsTotal() > 0)
		{
			counts.append(" | Checks: ").append(eval.getConditionsSatisfied()).append("/").append(eval.getConditionsTotal());
		}
		if (eval.getRemindersTotal() > 0)
		{
			counts.append(" | Rem: ").append(eval.getRemindersChecked()).append("/").append(eval.getRemindersTotal());
		}
		JLabel countsLbl = new JLabel(counts.toString());
		countsLbl.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		countsLbl.setFont(countsLbl.getFont().deriveFont(10.5f));
		countsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(countsLbl);
		card.add(Box.createVerticalStrut(7));

		if (ready)
		{
			JButton doneBtn = flatButton("Ready - Stop Tracking", READY_GREEN);
			doneBtn.setForeground(Color.BLACK);
			doneBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
			doneBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
			doneBtn.setToolTipText("Finish this checklist, clear HUD and bank highlights, and reset manual reminders for next time");
			doneBtn.addActionListener(e -> plugin.completeActiveChecklist());
			card.add(doneBtn);
			card.add(Box.createVerticalStrut(5));
		}

		int secondaryCols = ready
			? (checklist.isBuiltIn() ? 2 : 3)
			: (checklist.isBuiltIn() ? 3 : 4);
		JPanel actions = new JPanel(new GridLayout(1, secondaryCols, 4, 0));
		actions.setOpaque(false);
		actions.setAlignmentX(Component.LEFT_ALIGNMENT);
		actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

		if (!ready)
		{
			JButton deselectBtn = flatButton("Deselect", SURFACE_ELEVATED);
			deselectBtn.addActionListener(e -> plugin.clearActiveChecklist());
			actions.add(deselectBtn);
		}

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

			boolean isChargeWarn = "Charge Warning".equals(cond.getLabel());
			JLabel left = new JLabel(
				isChargeWarn ? cond.getCurrentValue() : cond.getLabel(),
				cond.isSatisfied() ? CHECK_ICON : CROSS_ICON,
				SwingConstants.LEFT
			);
			left.setForeground(isChargeWarn ? MISSING_RED : Color.WHITE);
			left.setFont(left.getFont().deriveFont(isChargeWarn ? Font.BOLD : Font.PLAIN, 10.8f));
			row.add(left, BorderLayout.CENTER);

			if (!isChargeWarn)
			{
				String rightText = cond.isSatisfied()
					? cond.getCurrentValue()
					: (cond.getCurrentValue() + " / " + cond.getExpectedValue());
				JLabel right = new JLabel(rightText);
				right.setForeground(cond.isSatisfied() ? READY_GREEN : MISSING_RED);
				right.setFont(right.getFont().deriveFont(Font.BOLD, 10.5f));
				row.add(right, BorderLayout.EAST);
			}

			card.add(row);
			card.add(Box.createVerticalStrut(3));
		}

		return card;
	}

	private JPanel buildRemindersCard(ChecklistEvaluation eval)
	{
		String checklistId = eval.getChecklist().getId();
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(SURFACE_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(eval.getRemindersChecked() == eval.getRemindersTotal() ? new Color(40, 118, 76) : WARN_GOLD),
			new EmptyBorder(7, 8, 7, 8)
		));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel headerRow = new JPanel(new BorderLayout(4, 0));
		headerRow.setOpaque(false);
		headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel header = new JLabel("Manual Reminders");
		header.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		header.setFont(header.getFont().deriveFont(Font.BOLD, 10.5f));
		headerRow.add(header, BorderLayout.WEST);

		JPanel remActions = new JPanel(new GridLayout(1, 2, 3, 0));
		remActions.setOpaque(false);
		JButton allBtn = flatButton("All", PILL_ACTIVE);
		allBtn.setFont(allBtn.getFont().deriveFont(Font.BOLD, 9.5f));
		allBtn.setBorder(new EmptyBorder(2, 5, 2, 5));
		allBtn.addActionListener(e -> plugin.setAllRemindersChecked(checklistId, true));
		JButton resetBtn = flatButton("Reset", SURFACE_ELEVATED);
		resetBtn.setFont(resetBtn.getFont().deriveFont(Font.BOLD, 9.5f));
		resetBtn.setBorder(new EmptyBorder(2, 5, 2, 5));
		resetBtn.addActionListener(e -> plugin.setAllRemindersChecked(checklistId, false));
		remActions.add(allBtn);
		remActions.add(resetBtn);
		headerRow.add(remActions, BorderLayout.EAST);
		card.add(headerRow);
		card.add(Box.createVerticalStrut(5));

		for (ReminderCheck rem : eval.getReminders())
		{
			JPanel remRow = new JPanel(new BorderLayout(5, 0));
			remRow.setOpaque(false);
			remRow.setBorder(new EmptyBorder(2, 0, 2, 0));
			remRow.setAlignmentX(Component.LEFT_ALIGNMENT);
			remRow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

			JLabel iconLbl = new JLabel(rem.isChecked() ? BOX_CHECKED_ICON : BOX_EMPTY_ICON);
			iconLbl.setVerticalAlignment(SwingConstants.TOP);
			iconLbl.setBorder(new EmptyBorder(1, 0, 0, 0));
			remRow.add(iconLbl, BorderLayout.WEST);

			JTextArea textArea = wrappingText(rem.getText(), rem.isChecked() ? READY_GREEN : Color.WHITE, 11f);
			textArea.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			remRow.add(textArea, BorderLayout.CENTER);

			MouseAdapter toggleClick = new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					plugin.toggleReminder(checklistId, rem.getText());
				}
			};
			remRow.addMouseListener(toggleClick);
			iconLbl.addMouseListener(toggleClick);
			textArea.addMouseListener(toggleClick);
			card.add(remRow);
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
		int hiddenSatisfied = 0;
		int rendered = 0;

		for (ItemEvaluation itemEval : eval.getItemsSortedMissingFirst())
		{
			if (itemEval.getItem().isOptional() && !showOptional)
			{
				hiddenOptional++;
				continue;
			}
			if (missingOnlyFilter && itemEval.isSatisfied())
			{
				hiddenSatisfied++;
				continue;
			}
			container.add(buildItemCard(itemEval, snap));
			container.add(Box.createVerticalStrut(4));
			rendered++;
		}

		if (eval.getItems().isEmpty())
		{
			JLabel empty = new JLabel("No items in this checklist yet.");
			empty.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			empty.setBorder(new EmptyBorder(6, 4, 6, 4));
			container.add(empty);
		}
		else if (rendered == 0 && missingOnlyFilter)
		{
			JLabel allSet = new JLabel("All visible items are satisfied.");
			allSet.setForeground(READY_GREEN);
			allSet.setFont(allSet.getFont().deriveFont(Font.BOLD, 11f));
			allSet.setBorder(new EmptyBorder(6, 4, 6, 4));
			container.add(allSet);
		}

		if (hiddenSatisfied > 0 || hiddenOptional > 0)
		{
			List<String> parts = new ArrayList<>();
			if (hiddenSatisfied > 0)
			{
				parts.add(hiddenSatisfied + " satisfied hidden");
			}
			if (hiddenOptional > 0)
			{
				parts.add(hiddenOptional + " optional hidden");
			}
			JLabel hidden = new JLabel(String.join(" | ", parts));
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
			if (img != null)
			{
				img.addTo(iconLabel);
			}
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

		String resolvedItemName = plugin.getCachedItemName(itemEval.getRecommendedItemId());
		String recName = item.resolveGroup() != null ? resolvedItemName : null;
		boolean showBankCount = snap != null && snap.isLoggedIn() && !snap.isUltimateIronman()
			&& status != ItemStatus.SATISFIED && itemEval.getInBankCount() > 0;
		JTextArea recArea = null;

		if (recName != null && !recName.isEmpty() && snap != null && snap.isLoggedIn())
		{
			boolean multiPieceOutfit = item.getScope() == ItemSlotScope.EQUIPMENT && itemEval.getRequiredCount() > 1;
			boolean optionalNotOwnedInBank = status == ItemStatus.OPTIONAL_MISSING
				&& !snap.isUltimateIronman()
				&& !snap.getBankCounts().isEmpty()
				&& itemEval.getInBankCount() == 0;

			if (multiPieceOutfit)
			{
				if (status == ItemStatus.SATISFIED)
				{
					recArea = wrappingText("Full set equipped", READY_GREEN, 10f);
				}
				else if (itemEval.getOwnedCount() > 0)
				{
					recArea = wrappingText("Equipped " + itemEval.getOwnedCount() + "/" + itemEval.getRequiredCount(), WARN_GOLD, 10f);
				}
				else if (itemEval.isRecommendedFromBank())
				{
					recArea = wrappingText("Pieces in bank: " + itemEval.getInBankCount(), BANK_BLUE, 10f);
				}
				else if (optionalNotOwnedInBank)
				{
					recArea = wrappingText("Not in bank", ColorScheme.LIGHT_GRAY_COLOR, 10f);
				}
			}
			else if (optionalNotOwnedInBank)
			{
				recArea = wrappingText("Not in bank (" + recName + ")", ColorScheme.LIGHT_GRAY_COLOR, 10f);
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
				recArea = wrappingText(prefix + recName, recColor, 10f);
			}
			if (recArea != null)
			{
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

		if (status != ItemStatus.SATISFIED)
		{
			String copyTarget = (resolvedItemName != null && !resolvedItemName.isEmpty())
				? resolvedItemName
				: stripParentheticalHint(item.getLabel());
			Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
			card.setCursor(hand);
			labelArea.setCursor(hand);
			if (recArea != null)
			{
				recArea.setCursor(hand);
			}
			card.setToolTipText("Click to copy \"" + copyTarget + "\" for bank search");
			MouseAdapter copyClick = new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					copyTextToClipboard(copyTarget);
				}
			};
			card.addMouseListener(copyClick);
			mid.addMouseListener(copyClick);
			labelArea.addMouseListener(copyClick);
			if (recArea != null)
			{
				recArea.addMouseListener(copyClick);
			}
			subLbl.addMouseListener(copyClick);
			iconLabel.addMouseListener(copyClick);
			rightLbl.addMouseListener(copyClick);
		}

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

	private JButton createStarButton(String checklistId)
	{
		boolean fav = plugin.isFavorite(checklistId);
		JButton btn = new JButton(fav ? STAR_FILLED : STAR_OUTLINE);
		btn.setOpaque(false);
		btn.setContentAreaFilled(false);
		btn.setBorderPainted(false);
		btn.setFocusPainted(false);
		btn.setBorder(new EmptyBorder(2, 2, 2, 2));
		btn.setToolTipText(fav ? "Unpin favorite checklist" : "Pin checklist to top");
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.addActionListener(e -> plugin.toggleFavorite(checklistId));
		return btn;
	}

	private void copyTextToClipboard(String text)
	{
		try
		{
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
			showToast("Copied: " + text);
		}
		catch (IllegalStateException ex)
		{
			showToast("Clipboard busy - try again");
		}
	}

	private static String stripParentheticalHint(String label)
	{
		if (label == null)
		{
			return "";
		}
		int idx = label.indexOf(" (");
		return idx > 0 ? label.substring(0, idx).trim() : label;
	}

	public void showToastMessage(String message)
	{
		showToast(message);
	}

	private void showToast(String message)
	{
		toastLabel.setText(message);
		toastLabel.setVisible(true);
		toastClearTimer.restart();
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
		try
		{
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(json), null);
			showToast("Copied JSON: " + checklist.getName());
		}
		catch (IllegalStateException ex)
		{
			showToast("Clipboard busy - try again");
		}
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

	private void loadPersistedUiFilters()
	{
		String savedCat = configManager.getConfiguration(TripChecklistConfig.GROUP, KEY_CATEGORY_FILTER);
		if (savedCat == null || savedCat.isEmpty() || "ALL".equals(savedCat))
		{
			categoryFilter = null;
		}
		else
		{
			try
			{
				categoryFilter = ChecklistCategory.valueOf(savedCat);
			}
			catch (IllegalArgumentException ex)
			{
				categoryFilter = null;
			}
		}

		String savedMissing = configManager.getConfiguration(TripChecklistConfig.GROUP, KEY_MISSING_ONLY);
		missingOnlyFilter = Boolean.parseBoolean(savedMissing);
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
			g2.setColor(PROGRESS_TRACK);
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

	private static final class CheckboxGlyphIcon implements Icon
	{
		private final boolean checked;
		private final Color color;

		CheckboxGlyphIcon(boolean checked, Color color)
		{
			this.checked = checked;
			this.color = color;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			g2.drawRoundRect(x + 1, y + 1, 10, 10, 2, 2);
			if (checked)
			{
				g2.drawLine(x + 3, y + 6, x + 5, y + 8);
				g2.drawLine(x + 5, y + 8, x + 9, y + 3);
			}
			g2.dispose();
		}

		@Override
		public int getIconWidth()
		{
			return 13;
		}

		@Override
		public int getIconHeight()
		{
			return 13;
		}
	}

	private static final class StarIcon implements Icon
	{
		private final boolean filled;
		private final Color color;

		StarIcon(boolean filled, Color color)
		{
			this.filled = filled;
			this.color = color;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			Polygon star = new Polygon();
			double cx = x + 6.5;
			double cy = y + 6.5;
			for (int i = 0; i < 10; i++)
			{
				double angle = Math.toRadians(-90 + i * 36);
				double radius = (i % 2 == 0) ? 6.0 : 2.6;
				star.addPoint((int) Math.round(cx + Math.cos(angle) * radius), (int) Math.round(cy + Math.sin(angle) * radius));
			}
			if (filled)
			{
				g2.fillPolygon(star);
			}
			else
			{
				g2.drawPolygon(star);
			}
			g2.dispose();
		}

		@Override
		public int getIconWidth()
		{
			return 13;
		}

		@Override
		public int getIconHeight()
		{
			return 13;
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
