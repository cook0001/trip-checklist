package com.tripchecklist;

import com.google.gson.Gson;
import com.google.inject.Provides;
import com.tripchecklist.data.BuiltInPresets;
import com.tripchecklist.data.ChecklistCategory;
import com.tripchecklist.data.PlayerLoadoutSnapshot;
import com.tripchecklist.data.TripChecklist;
import com.tripchecklist.logic.ChecklistEvaluator;
import com.tripchecklist.logic.ChecklistEvaluator.ChecklistEvaluation;
import com.tripchecklist.logic.ChecklistEvaluator.ItemEvaluation;
import com.tripchecklist.logic.ChecklistSerializer;
import com.tripchecklist.logic.LoadoutCapture;
import com.tripchecklist.overlay.BankChecklistOverlay;
import com.tripchecklist.overlay.TripHudOverlay;
import com.tripchecklist.ui.TripChecklistPanel;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemComposition;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.http.api.item.ItemPrice;

@PluginDescriptor(
	name = "Trip Checklist",
	description = "Pre-trip readiness checklists with inventory, gear, rune pouch, spellbook, open-bank missing item highlights, and compact HUD",
	tags = {"checklist", "bank", "gear", "loadout", "inventory", "farm", "birdhouse", "bossing", "slayer", "clues", "skilling", "supplies"}
)
public class TripChecklistPlugin extends Plugin
{
	private static final String KEY_CUSTOM_CHECKLISTS = "customChecklistsJson";
	private static final String KEY_ACTIVE_CHECKLIST_ID = "activeChecklistId";

	private static final Set<Integer> TRACKED_VARBITS = new HashSet<>();

	static
	{
		TRACKED_VARBITS.add(VarbitID.SPELLBOOK);
		TRACKED_VARBITS.add(VarbitID.IRONMAN);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_1);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_2);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_3);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_4);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_5);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_TYPE_6);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_1);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_2);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_3);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_4);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_5);
		TRACKED_VARBITS.add(VarbitID.RUNE_POUCH_QUANTITY_6);
	}

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private Gson gson;

	@Inject
	private TripChecklistConfig config;

	@Inject
	private BankChecklistOverlay bankOverlay;

	@Inject
	private TripHudOverlay hudOverlay;

	private ChecklistSerializer serializer;
	private NavigationButton navButton;
	private TripChecklistPanel panel;

	private final List<TripChecklist> customChecklists = new ArrayList<>();
	private final Map<Integer, String> itemNameCache = new ConcurrentHashMap<>();

	@Nullable
	private volatile String activeChecklistId;

	@Getter
	private volatile PlayerLoadoutSnapshot latestSnapshot = PlayerLoadoutSnapshot.LOGGED_OUT;

	@Getter
	@Nullable
	private volatile ChecklistEvaluation activeEvaluation;

	@Provides
	TripChecklistConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(TripChecklistConfig.class);
	}

	@Override
	protected void startUp()
	{
		serializer = new ChecklistSerializer(gson);
		loadPersistedState();

		panel = new TripChecklistPanel(this, config, configManager, itemManager);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/tripchecklist/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Trip Checklist")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		overlayManager.add(bankOverlay);
		overlayManager.add(hudOverlay);

		clientThread.invokeLater(this::refreshSnapshotOnClientThread);
	}

	@Override
	protected void shutDown()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		overlayManager.remove(bankOverlay);
		overlayManager.remove(hudOverlay);
		panel = null;
		latestSnapshot = PlayerLoadoutSnapshot.LOGGED_OUT;
		activeEvaluation = null;
		customChecklists.clear();
		itemNameCache.clear();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGGED_IN)
		{
			clientThread.invokeLater(this::refreshSnapshotOnClientThread);
		}
		else if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			latestSnapshot = PlayerLoadoutSnapshot.LOGGED_OUT;
			recomputeActiveEvaluation();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.INV || id == InventoryID.WORN || id == InventoryID.BANK)
		{
			refreshSnapshotOnClientThread();
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (TRACKED_VARBITS.contains(event.getVarbitId()) || event.getVarpId() == VarPlayerID.SA_ENERGY)
		{
			refreshSnapshotOnClientThread();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() == Skill.PRAYER || latestSnapshot.getSkillLevel(event.getSkill()) != event.getLevel())
		{
			refreshSnapshotOnClientThread();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		PlayerLoadoutSnapshot prev = latestSnapshot;
		Widget bankWidget = client.getWidget(InterfaceID.Bankmain.ITEMS_CONTAINER);
		boolean bankOpenNow = bankWidget != null && !bankWidget.isHidden();
		int runPctNow = Math.min(100, Math.max(0, client.getEnergy() / 100));
		int specPctNow = Math.min(100, Math.max(0, client.getVarpValue(VarPlayerID.SA_ENERGY) / 10));

		if (!prev.isLoggedIn()
			|| prev.isBankOpen() != bankOpenNow
			|| prev.getRunEnergyPercent() != runPctNow
			|| prev.getSpecEnergyPercent() != specPctNow)
		{
			refreshSnapshotOnClientThread();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!TripChecklistConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		recomputeActiveEvaluation();
	}

	public synchronized List<TripChecklist> getAllChecklists()
	{
		List<TripChecklist> combined = new ArrayList<>(customChecklists.size() + BuiltInPresets.all().size());
		combined.addAll(customChecklists);
		combined.addAll(BuiltInPresets.all());
		return Collections.unmodifiableList(combined);
	}

	@Nullable
	public synchronized TripChecklist findChecklistById(@Nullable String id)
	{
		if (id == null || id.isEmpty())
		{
			return null;
		}
		for (TripChecklist custom : customChecklists)
		{
			if (id.equals(custom.getId()))
			{
				return custom;
			}
		}
		for (TripChecklist preset : BuiltInPresets.all())
		{
			if (id.equals(preset.getId()))
			{
				return preset;
			}
		}
		return null;
	}

	@Nullable
	public String getActiveChecklistId()
	{
		return activeChecklistId;
	}

	public void selectChecklist(@Nullable String checklistId)
	{
		TripChecklist found = findChecklistById(checklistId);
		activeChecklistId = found != null ? found.getId() : null;
		if (activeChecklistId != null)
		{
			configManager.setConfiguration(TripChecklistConfig.GROUP, KEY_ACTIVE_CHECKLIST_ID, activeChecklistId);
		}
		else
		{
			configManager.unsetConfiguration(TripChecklistConfig.GROUP, KEY_ACTIVE_CHECKLIST_ID);
		}
		recomputeActiveEvaluation();
	}

	public void clearActiveChecklist()
	{
		selectChecklist(null);
	}

	public synchronized void saveCustomChecklist(TripChecklist checklist)
	{
		if (checklist == null || checklist.isBuiltIn())
		{
			return;
		}
		int replaceIndex = -1;
		for (int i = 0; i < customChecklists.size(); i++)
		{
			if (customChecklists.get(i).getId().equals(checklist.getId()))
			{
				replaceIndex = i;
				break;
			}
		}
		if (replaceIndex >= 0)
		{
			customChecklists.set(replaceIndex, checklist);
		}
		else
		{
			customChecklists.add(0, checklist);
		}
		persistCustomChecklists();
		activeChecklistId = checklist.getId();
		configManager.setConfiguration(TripChecklistConfig.GROUP, KEY_ACTIVE_CHECKLIST_ID, activeChecklistId);
		recomputeActiveEvaluation();
	}

	public synchronized void deleteCustomChecklist(String id)
	{
		if (id == null)
		{
			return;
		}
		boolean removed = customChecklists.removeIf(c -> id.equals(c.getId()));
		if (!removed)
		{
			return;
		}
		persistCustomChecklists();
		if (id.equals(activeChecklistId))
		{
			activeChecklistId = null;
			configManager.unsetConfiguration(TripChecklistConfig.GROUP, KEY_ACTIVE_CHECKLIST_ID);
		}
		recomputeActiveEvaluation();
	}

	public String exportChecklistJson(TripChecklist checklist)
	{
		return serializer.exportSingleJson(checklist);
	}

	public TripChecklist importChecklistJson(String json)
	{
		TripChecklist imported = serializer.importSingleJson(json);
		saveCustomChecklist(imported);
		return imported;
	}

	public void captureCurrentLoadout(String name, ChecklistCategory category, Consumer<TripChecklist> onCaptured)
	{
		clientThread.invokeLater(() ->
		{
			PlayerLoadoutSnapshot snapshot = PlayerLoadoutSnapshot.fromClient(client, itemManager);
			latestSnapshot = snapshot;
			TripChecklist captured = LoadoutCapture.capture(
				name,
				category,
				snapshot,
				config.collapseSmartGroupsOnCapture(),
				this::resolveItemNameOnClientThread
			);
			saveCustomChecklist(captured);
			if (onCaptured != null)
			{
				SwingUtilities.invokeLater(() -> onCaptured.accept(captured));
			}
		});
	}

	public void searchItems(String query, Consumer<List<ItemPrice>> onResults)
	{
		String trimmed = query != null ? query.trim() : "";
		if (trimmed.length() < 2)
		{
			SwingUtilities.invokeLater(() -> onResults.accept(Collections.emptyList()));
			return;
		}
		clientThread.invokeLater(() ->
		{
			List<ItemPrice> hits = itemManager.search(trimmed);
			List<ItemPrice> limited = hits.size() > 25 ? new ArrayList<>(hits.subList(0, 25)) : new ArrayList<>(hits);
			SwingUtilities.invokeLater(() -> onResults.accept(limited));
		});
	}

	@Nullable
	public String getCachedItemName(int itemId)
	{
		return itemId > 0 ? itemNameCache.get(itemId) : null;
	}

	private String resolveItemNameOnClientThread(int itemId)
	{
		ItemComposition comp = itemManager.getItemComposition(itemId);
		String name = comp != null && comp.getName() != null ? comp.getName() : ("Item #" + itemId);
		itemNameCache.put(itemId, name);
		return name;
	}

	private void refreshSnapshotOnClientThread()
	{
		latestSnapshot = PlayerLoadoutSnapshot.fromClient(client, itemManager);
		recomputeActiveEvaluation();
	}

	private void recomputeActiveEvaluation()
	{
		TripChecklist active = findChecklistById(activeChecklistId);
		if (active == null)
		{
			activeEvaluation = null;
			notifyPanel();
			return;
		}
		ChecklistEvaluation evaluated = ChecklistEvaluator.evaluate(active, latestSnapshot, config.highlightBestOwnedOnly());
		activeEvaluation = evaluated;

		List<Integer> uncachedIds = new ArrayList<>();
		for (ItemEvaluation itemEval : evaluated.getItems())
		{
			int recId = itemEval.getRecommendedItemId();
			if (recId > 0 && !itemNameCache.containsKey(recId))
			{
				uncachedIds.add(recId);
			}
		}
		if (!uncachedIds.isEmpty())
		{
			clientThread.invokeLater(() ->
			{
				for (int id : uncachedIds)
				{
					resolveItemNameOnClientThread(id);
				}
				notifyPanel();
			});
		}
		notifyPanel();
	}

	private void notifyPanel()
	{
		TripChecklistPanel currentPanel = panel;
		if (currentPanel != null)
		{
			SwingUtilities.invokeLater(currentPanel::refresh);
		}
	}

	private synchronized void loadPersistedState()
	{
		customChecklists.clear();
		String savedJson = configManager.getConfiguration(TripChecklistConfig.GROUP, KEY_CUSTOM_CHECKLISTS);
		customChecklists.addAll(serializer.deserializeCustomList(savedJson));

		String savedActiveId = configManager.getConfiguration(TripChecklistConfig.GROUP, KEY_ACTIVE_CHECKLIST_ID);
		activeChecklistId = findChecklistById(savedActiveId) != null ? savedActiveId : null;
	}

	private void persistCustomChecklists()
	{
		String json = serializer.serializeCustomList(customChecklists);
		configManager.setConfiguration(TripChecklistConfig.GROUP, KEY_CUSTOM_CHECKLISTS, json);
	}
}
