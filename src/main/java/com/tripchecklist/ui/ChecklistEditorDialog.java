package com.tripchecklist.ui;

import com.tripchecklist.TripChecklistPlugin;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.ChecklistItem;
import com.tripchecklist.data.ItemGroup;
import com.tripchecklist.data.ItemSlotScope;
import com.tripchecklist.data.SpellbookType;
import com.tripchecklist.data.TripChecklist;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.http.api.item.ItemPrice;

public class ChecklistEditorDialog extends JDialog
{
	private static final Color ACCENT_GREEN = new Color(46, 178, 112);
	private static final Color ACCENT_GOLD = new Color(224, 170, 44);
	private static final Color DANGER_RED = new Color(196, 68, 68);
	private static final Color SURFACE_CARD = new Color(36, 39, 44);
	private static final Color BORDER_SUBTLE = new Color(58, 63, 71);

	private final TripChecklistPlugin plugin;
	private final TripChecklist editingSource;
	private final Consumer<TripChecklist> onSave;
	private final List<ChecklistItem> workingItems = new ArrayList<>();

	private final JTextField nameField = new JTextField();
	private final JComboBox<ChecklistCategory> categoryCombo = new JComboBox<>(ChecklistCategory.values());
	private final JComboBox<SpellbookType> spellbookCombo = new JComboBox<>(SpellbookType.values());
	private final JSpinner prayerSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
	private final JSpinner runSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
	private final JSpinner specSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
	private final JSpinner freeSlotsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 28, 1));
	private final JTextField notesField = new JTextField();
	private final JTextField remindersField = new JTextField();
	private boolean checkRangedAmmo;
	private JButton ammoToggleBtn;

	private final JTextField searchField = new JTextField();
	private final DefaultListModel<ItemPrice> searchModel = new DefaultListModel<>();
	private final JList<ItemPrice> searchList = new JList<>(searchModel);
	private final JComboBox<ItemGroup> groupCombo = new JComboBox<>(ItemGroup.values());
	private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
	private final JComboBox<ItemSlotScope> scopeCombo = new JComboBox<>(ItemSlotScope.values());
	private boolean addOptional;
	private boolean addRunePouch;

	private final JPanel itemsListPanel = new JPanel();

	public ChecklistEditorDialog(
		Window owner,
		TripChecklistPlugin plugin,
		TripChecklist source,
		Consumer<TripChecklist> onSave)
	{
		super(owner, "Edit Checklist - " + source.getName(), ModalityType.APPLICATION_MODAL);
		this.plugin = plugin;
		this.editingSource = source;
		this.onSave = onSave;

		if (source.getItems() != null)
		{
			for (ChecklistItem item : source.getItems())
			{
				workingItems.add(item.toBuilder().build());
			}
		}

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setMinimumSize(new Dimension(520, 620));
		setPreferredSize(new Dimension(540, 660));
		buildUi();
		populateHeaderFields();
		rebuildItemsList();
		pack();
		setLocationRelativeTo(owner);
	}

	private void buildUi()
	{
		JPanel root = new JPanel(new BorderLayout(0, 10));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);
		root.setBorder(new EmptyBorder(12, 12, 12, 12));

		root.add(buildMetadataPanel(), BorderLayout.NORTH);

		JPanel center = new JPanel(new BorderLayout(0, 10));
		center.setOpaque(false);
		center.add(buildAddItemPanel(), BorderLayout.NORTH);
		center.add(buildItemsScrollPanel(), BorderLayout.CENTER);
		root.add(center, BorderLayout.CENTER);

		root.add(buildFooterPanel(), BorderLayout.SOUTH);
		setContentPane(root);
	}

	private JPanel buildMetadataPanel()
	{
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(8, 10, 8, 10)
		));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(3, 4, 3, 4);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		panel.add(mutedLabel("Name"), gbc);
		gbc.gridx = 1;
		gbc.gridwidth = 3;
		gbc.weightx = 1.0;
		panel.add(nameField, gbc);

		gbc.gridwidth = 1;
		gbc.gridy = 1;
		gbc.gridx = 0;
		gbc.weightx = 0;
		panel.add(mutedLabel("Category"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 0.5;
		panel.add(categoryCombo, gbc);
		gbc.gridx = 2;
		gbc.weightx = 0;
		panel.add(mutedLabel("Spellbook"), gbc);
		gbc.gridx = 3;
		gbc.weightx = 0.5;
		panel.add(spellbookCombo, gbc);

		gbc.gridy = 2;
		gbc.gridx = 0;
		gbc.weightx = 0;
		panel.add(mutedLabel("Checks"), gbc);
		JPanel thresholds = new JPanel(new GridLayout(1, 4, 5, 0));
		thresholds.setOpaque(false);
		thresholds.add(labeledSpinner("Pray%", prayerSpinner));
		thresholds.add(labeledSpinner("Run%", runSpinner));
		thresholds.add(labeledSpinner("Spec%", specSpinner));
		thresholds.add(labeledSpinner("Free", freeSlotsSpinner));
		gbc.gridx = 1;
		gbc.gridwidth = 3;
		gbc.weightx = 1.0;
		panel.add(thresholds, gbc);

		gbc.gridwidth = 1;
		gbc.gridy = 3;
		gbc.gridx = 0;
		gbc.weightx = 0;
		panel.add(mutedLabel("Reminders"), gbc);
		remindersField.setToolTipText("Semicolon-separated manual reminders (e.g. Set quick-prayers; Check Slayer task)");
		gbc.gridx = 1;
		gbc.gridwidth = 2;
		gbc.weightx = 0.75;
		panel.add(remindersField, gbc);
		ammoToggleBtn = createTogglePill("Ranged Ammo", false);
		ammoToggleBtn.addActionListener(e ->
		{
			checkRangedAmmo = !checkRangedAmmo;
			styleTogglePill(ammoToggleBtn, checkRangedAmmo, ACCENT_GOLD);
		});
		gbc.gridx = 3;
		gbc.gridwidth = 1;
		gbc.weightx = 0.25;
		panel.add(ammoToggleBtn, gbc);

		gbc.gridwidth = 1;
		gbc.gridy = 4;
		gbc.gridx = 0;
		gbc.weightx = 0;
		panel.add(mutedLabel("Notes"), gbc);
		gbc.gridx = 1;
		gbc.gridwidth = 3;
		gbc.weightx = 1.0;
		panel.add(notesField, gbc);

		return panel;
	}

	private JPanel buildAddItemPanel()
	{
		JPanel container = new JPanel();
		container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
		container.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		container.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(8, 10, 8, 10)
		));

		JLabel title = new JLabel("Add Item or Smart Group");
		title.setForeground(Color.WHITE);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 12f));
		title.setAlignmentX(Component.LEFT_ALIGNMENT);
		container.add(title);
		container.add(Box.createVerticalStrut(6));

		JPanel optionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
		optionsRow.setOpaque(false);
		optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		optionsRow.add(mutedLabel("Qty"));
		qtySpinner.setPreferredSize(new Dimension(64, 24));
		optionsRow.add(qtySpinner);
		optionsRow.add(mutedLabel("Slot"));
		optionsRow.add(scopeCombo);

		JButton optToggle = createTogglePill("Optional", false);
		optToggle.addActionListener(e ->
		{
			addOptional = !addOptional;
			styleTogglePill(optToggle, addOptional, ACCENT_GOLD);
		});
		optionsRow.add(optToggle);

		JButton pouchToggle = createTogglePill("Rune Pouch", false);
		pouchToggle.addActionListener(e ->
		{
			addRunePouch = !addRunePouch;
			styleTogglePill(pouchToggle, addRunePouch, new Color(88, 166, 255));
		});
		optionsRow.add(pouchToggle);
		container.add(optionsRow);
		container.add(Box.createVerticalStrut(6));

		JPanel groupRow = new JPanel(new BorderLayout(6, 0));
		groupRow.setOpaque(false);
		groupRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		groupCombo.setRenderer(new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus)
			{
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof ItemGroup)
				{
					setText(((ItemGroup) value).getDisplayName());
				}
				return this;
			}
		});
		groupRow.add(groupCombo, BorderLayout.CENTER);
		JButton addGroupBtn = flatButton("Add Group", ACCENT_GREEN);
		addGroupBtn.addActionListener(e ->
		{
			commitSpinner(qtySpinner);
			ItemGroup selected = (ItemGroup) groupCombo.getSelectedItem();
			if (selected != null)
			{
				workingItems.add(ChecklistItem.group(
					selected.getDisplayName(),
					selected,
					(Integer) qtySpinner.getValue(),
					(ItemSlotScope) scopeCombo.getSelectedItem(),
					addOptional
				));
				rebuildItemsList();
			}
		});
		groupRow.add(addGroupBtn, BorderLayout.EAST);
		container.add(groupRow);
		container.add(Box.createVerticalStrut(6));

		JPanel searchBar = new JPanel(new BorderLayout(6, 0));
		searchBar.setOpaque(false);
		searchBar.setAlignmentX(Component.LEFT_ALIGNMENT);
		searchField.setToolTipText("Search GE-tradeable item name or enter numeric Item ID");
		JButton searchBtn = flatButton("Search", ColorScheme.MEDIUM_GRAY_COLOR);
		Runnable runSearch = () ->
		{
			String query = searchField.getText() != null ? searchField.getText().trim() : "";
			try
			{
				int parsedId = Integer.parseInt(query);
				if (parsedId > 0)
				{
					searchModel.clear();
					ItemPrice direct = new ItemPrice();
					direct.setId(parsedId);
					direct.setName("Item #" + parsedId);
					searchModel.addElement(direct);
					searchList.setSelectedIndex(0);
					return;
				}
			}
			catch (NumberFormatException ignored)
			{
			}
			plugin.searchItems(query, hits ->
			{
				searchModel.clear();
				for (ItemPrice hit : hits)
				{
					searchModel.addElement(hit);
				}
			});
		};
		searchBtn.addActionListener(e -> runSearch.run());
		searchField.addActionListener(e -> runSearch.run());
		searchBar.add(searchField, BorderLayout.CENTER);
		searchBar.add(searchBtn, BorderLayout.EAST);
		container.add(searchBar);
		container.add(Box.createVerticalStrut(4));

		searchList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		searchList.setVisibleRowCount(4);
		searchList.setBackground(SURFACE_CARD);
		searchList.setForeground(Color.WHITE);
		searchList.setCellRenderer(new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus)
			{
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof ItemPrice)
				{
					ItemPrice price = (ItemPrice) value;
					setText(price.getName() + " (#" + price.getId() + ")");
				}
				return this;
			}
		});
		JScrollPane searchScroll = new JScrollPane(searchList);
		searchScroll.setPreferredSize(new Dimension(460, 82));
		searchScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
		container.add(searchScroll);
		container.add(Box.createVerticalStrut(4));

		JButton addExactBtn = flatButton("Add Selected Item", ACCENT_GREEN);
		addExactBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
		addExactBtn.addActionListener(e ->
		{
			commitSpinner(qtySpinner);
			ItemPrice selected = searchList.getSelectedValue();
			if (selected == null)
			{
				JOptionPane.showMessageDialog(this, "Search a GE item or enter a numeric Item ID first.", "No Item Selected", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			workingItems.add(ChecklistItem.builder()
				.label(selected.getName())
				.itemId(selected.getId())
				.quantity((Integer) qtySpinner.getValue())
				.scope((ItemSlotScope) scopeCombo.getSelectedItem())
				.optional(addOptional)
				.checkRunePouch(addRunePouch)
				.build());
			rebuildItemsList();
		});
		container.add(addExactBtn);

		return container;
	}

	private JScrollPane buildItemsScrollPanel()
	{
		itemsListPanel.setLayout(new BoxLayout(itemsListPanel, BoxLayout.Y_AXIS));
		itemsListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		JScrollPane scroll = new JScrollPane(itemsListPanel);
		scroll.setBorder(BorderFactory.createTitledBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			"Checklist Items",
			0,
			0,
			null,
			ColorScheme.LIGHT_GRAY_COLOR
		));
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	private JPanel buildFooterPanel()
	{
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		footer.setOpaque(false);

		JButton cancelBtn = flatButton("Cancel", ColorScheme.MEDIUM_GRAY_COLOR);
		cancelBtn.addActionListener(e -> dispose());

		JButton saveBtn = flatButton("Save Checklist", ACCENT_GREEN);
		saveBtn.addActionListener(e -> saveAndClose());

		footer.add(cancelBtn);
		footer.add(saveBtn);
		return footer;
	}

	private void populateHeaderFields()
	{
		nameField.setText(editingSource.getName());
		categoryCombo.setSelectedItem(editingSource.getCategory() != null ? editingSource.getCategory() : ChecklistCategory.CUSTOM);
		spellbookCombo.setSelectedItem(editingSource.getRequiredSpellbook() != null ? editingSource.getRequiredSpellbook() : SpellbookType.ANY);
		prayerSpinner.setValue(editingSource.getMinPrayerPercent());
		runSpinner.setValue(editingSource.getMinRunEnergy());
		specSpinner.setValue(editingSource.getMinSpecPercent());
		freeSlotsSpinner.setValue(editingSource.getMinFreeSlots());
		checkRangedAmmo = editingSource.isCheckRangedAmmo();
		if (ammoToggleBtn != null)
		{
			styleTogglePill(ammoToggleBtn, checkRangedAmmo, ACCENT_GOLD);
		}
		remindersField.setText(editingSource.getReminders() != null ? String.join("; ", editingSource.getReminders()) : "");
		notesField.setText(editingSource.getNotes() != null ? editingSource.getNotes() : "");
	}

	private void rebuildItemsList()
	{
		itemsListPanel.removeAll();
		if (workingItems.isEmpty())
		{
			JLabel empty = mutedLabel("No items yet. Add a smart group or search for items above.");
			empty.setBorder(new EmptyBorder(12, 8, 12, 8));
			itemsListPanel.add(empty);
		}
		else
		{
			for (int i = 0; i < workingItems.size(); i++)
			{
				itemsListPanel.add(createItemRow(i, workingItems.get(i)));
				itemsListPanel.add(Box.createVerticalStrut(4));
			}
		}
		itemsListPanel.revalidate();
		itemsListPanel.repaint();
	}

	private JPanel createItemRow(int index, ChecklistItem item)
	{
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setBackground(SURFACE_CARD);
		row.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER_SUBTLE),
			new EmptyBorder(5, 8, 5, 8)
		));
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

		StringBuilder meta = new StringBuilder();
		meta.append(item.getScope() != null ? item.getScope().getDisplayName() : "Any");
		if (item.resolveGroup() != null)
		{
			meta.append(" | Group");
		}
		if (item.isCheckRunePouch())
		{
			meta.append(" | Pouch");
		}
		if (item.isOptional())
		{
			meta.append(" | Optional");
		}

		JPanel textCol = new JPanel(new GridLayout(2, 1));
		textCol.setOpaque(false);
		JLabel nameLbl = new JLabel(item.getLabel() + " (x" + item.getQuantity() + ")");
		nameLbl.setForeground(Color.WHITE);
		nameLbl.setFont(nameLbl.getFont().deriveFont(Font.BOLD, 11.5f));
		JLabel metaLbl = new JLabel(meta.toString());
		metaLbl.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		metaLbl.setFont(metaLbl.getFont().deriveFont(10f));
		textCol.add(nameLbl);
		textCol.add(metaLbl);
		row.add(textCol, BorderLayout.CENTER);

		JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
		controls.setOpaque(false);

		JButton minusBtn = compactButton("-", ColorScheme.MEDIUM_GRAY_COLOR);
		minusBtn.addActionListener(e ->
		{
			if (item.getQuantity() > 1)
			{
				item.setQuantity(item.getQuantity() - 1);
				rebuildItemsList();
			}
		});

		JButton plusBtn = compactButton("+", ColorScheme.MEDIUM_GRAY_COLOR);
		plusBtn.addActionListener(e ->
		{
			item.setQuantity(item.getQuantity() + 1);
			rebuildItemsList();
		});

		JButton optBtn = compactButton(item.isOptional() ? "Opt" : "Req",
			item.isOptional() ? ACCENT_GOLD : ColorScheme.MEDIUM_GRAY_COLOR);
		optBtn.addActionListener(e ->
		{
			item.setOptional(!item.isOptional());
			rebuildItemsList();
		});

		JButton removeBtn = compactButton("X", DANGER_RED);
		removeBtn.addActionListener(e ->
		{
			workingItems.remove(index);
			rebuildItemsList();
		});

		controls.add(minusBtn);
		controls.add(plusBtn);
		controls.add(optBtn);
		controls.add(removeBtn);
		row.add(controls, BorderLayout.EAST);

		return row;
	}

	private void saveAndClose()
	{
		String name = nameField.getText().trim();
		if (name.isEmpty())
		{
			JOptionPane.showMessageDialog(this, "Checklist name cannot be empty.", "Invalid Name", JOptionPane.WARNING_MESSAGE);
			return;
		}
		commitSpinner(prayerSpinner);
		commitSpinner(runSpinner);
		commitSpinner(specSpinner);
		commitSpinner(freeSlotsSpinner);

		Set<String> parsedRemindersSet = new LinkedHashSet<>();
		String rawReminders = remindersField.getText().trim();
		if (!rawReminders.isEmpty())
		{
			for (String part : rawReminders.split(";"))
			{
				String trimmed = part.trim();
				if (!trimmed.isEmpty())
				{
					parsedRemindersSet.add(trimmed);
				}
			}
		}
		List<String> parsedReminders = new ArrayList<>(parsedRemindersSet);

		TripChecklist saved = TripChecklist.builder()
			.id(editingSource.getId())
			.name(name)
			.category((ChecklistCategory) categoryCombo.getSelectedItem())
			.builtIn(false)
			.requiredSpellbook((SpellbookType) spellbookCombo.getSelectedItem())
			.minPrayerPercent((Integer) prayerSpinner.getValue())
			.minRunEnergy((Integer) runSpinner.getValue())
			.minSpecPercent((Integer) specSpinner.getValue())
			.minFreeSlots((Integer) freeSlotsSpinner.getValue())
			.checkRangedAmmo(checkRangedAmmo)
			.notes(notesField.getText().trim())
			.items(new ArrayList<>(workingItems))
			.reminders(parsedReminders)
			.build();
		onSave.accept(saved);
		dispose();
	}

	private static void commitSpinner(JSpinner spinner)
	{
		try
		{
			spinner.commitEdit();
		}
		catch (ParseException ignored)
		{
		}
	}

	private static JPanel labeledSpinner(String label, JSpinner spinner)
	{
		JPanel p = new JPanel(new BorderLayout(4, 0));
		p.setOpaque(false);
		p.add(mutedLabel(label), BorderLayout.WEST);
		p.add(spinner, BorderLayout.CENTER);
		return p;
	}

	private static JLabel mutedLabel(String text)
	{
		JLabel label = new JLabel(text);
		label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		label.setFont(label.getFont().deriveFont(11f));
		return label;
	}

	private static JButton flatButton(String text, Color bg)
	{
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setBorder(new EmptyBorder(5, 10, 5, 10));
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 11f));
		return btn;
	}

	private static JButton compactButton(String text, Color bg)
	{
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setBorder(new EmptyBorder(3, 6, 3, 6));
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 10f));
		return btn;
	}

	private static JButton createTogglePill(String text, boolean active)
	{
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 10.5f));
		styleTogglePill(btn, active, ACCENT_GOLD);
		return btn;
	}

	private static void styleTogglePill(JButton btn, boolean active, Color activeColor)
	{
		btn.setBackground(active ? activeColor : ColorScheme.MEDIUM_GRAY_COLOR);
		btn.setForeground(active ? Color.BLACK : Color.WHITE);
		btn.setBorder(new EmptyBorder(4, 8, 4, 8));
	}
}
