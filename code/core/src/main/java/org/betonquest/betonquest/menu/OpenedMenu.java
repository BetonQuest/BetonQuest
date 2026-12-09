package org.betonquest.betonquest.menu;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.BukkitManager;
import org.betonquest.betonquest.api.identifier.MenuIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.menu.event.MenuClickEvent;
import org.betonquest.betonquest.menu.event.MenuCloseEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Class representing a menu which is currently displayed to a player.
 */
public class OpenedMenu implements Listener {

    /**
     * Hashmap containing all currently opened menus.
     */
    private static final Map<UUID, OpenedMenu> OPENED_MENUS = new HashMap<>();

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The scheduler provider to schedule region-aware tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Online Profile the menu is opened for.
     */
    private final OnlineProfile onlineProfile;

    /**
     * Menu which is opened.
     */
    private final Menu data;

    /**
     * Resolved title to use.
     */
    private final Component resolvedTitle;

    /**
     * Actual displayed Menu Items.
     */
    private MenuItem[] items;

    /**
     * If the menu is closed.
     */
    private boolean closed;

    /**
     * Create a new Opened Menu and opens it for the profile.
     *
     * @param log               the custom {@link BetonQuestLogger} instance for this class
     * @param bukkitManager     the bukkit manager to register listener
     * @param onlineProfile     the online profile to open the menu
     * @param menu              the menu to open
     * @param schedulerProvider the scheduler provider to schedule region-aware tasks
     * @throws QuestException when the menu values cannot be resolved
     */
    public OpenedMenu(final BetonQuestLogger log, final BukkitManager bukkitManager, final OnlineProfile onlineProfile,
                      final Menu menu, final SchedulerProvider schedulerProvider) throws QuestException {
        this.log = log;
        this.schedulerProvider = schedulerProvider;
        // If player already has an open menu we close it first
        final OpenedMenu current = getMenu(onlineProfile);
        if (current != null) {
            current.close();
        }

        this.data = menu;
        this.onlineProfile = onlineProfile;
        this.resolvedTitle = data.getTitle(onlineProfile);
        this.data.runOpenActions(onlineProfile);
        final Inventory inventory = Bukkit.createInventory(null, data.getSize(), resolvedTitle);
        this.update(onlineProfile, inventory);
        onlineProfile.getPlayer().openInventory(inventory);
        bukkitManager.registerEvents(this);
        OPENED_MENUS.put(onlineProfile.getProfileUUID(), this);
    }

    /**
     * Returns the menu a player has opened.
     *
     * @param onlineProfile the player of the {@link OnlineProfile} to check for
     * @return the menu the player has opened or null if he has no open menus
     */
    @Nullable
    public static OpenedMenu getMenu(final OnlineProfile onlineProfile) {
        return OPENED_MENUS.get(onlineProfile.getProfileUUID());
    }

    /**
     * Closes the players menu from the {@link OnlineProfile} if he has one open.
     *
     * @param onlineProfile the player the menu is closed for
     */
    protected static void closeMenu(final OnlineProfile onlineProfile) {
        final OpenedMenu menu = getMenu(onlineProfile);
        if (menu == null) {
            return;
        }
        menu.close();
    }

    /**
     * Closes all currently opened menus.
     * <p>
     * Called when the plugin unloads to prevent glitching menus.
     */
    public static void closeAll() {
        for (final OpenedMenu openedMenu : OPENED_MENUS.values()) {
            openedMenu.close();
        }
    }

    /**
     * Get the closed state.
     *
     * @return true if menu was closed
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Get the id.
     *
     * @return the id of this menu
     */
    public final MenuIdentifier getId() {
        return this.data.getMenuID();
    }

    /**
     * Get the represented Menu.
     *
     * @return the menu object containing all data
     */
    public Menu getData() {
        return this.data;
    }

    /**
     * Get the profile this opened menu is for.
     *
     * @return the player the menu is displayed to
     */
    public OnlineProfile getProfile() {
        return onlineProfile;
    }

    /**
     * Get the menu inventory.
     *
     * @return the inventory which shows the menu
     */
    public Inventory getInventory() {
        return this.getProfile().getPlayer().getOpenInventory().getTopInventory();
    }

    /**
     * Closes the menu.
     */
    public void close() {
        getProfile().getPlayer().closeInventory();
        closed = true;
    }

    /**
     * (Re-)adds all items to the inventory.
     *
     * @param onlineProfile the player the menu is displayed to
     * @param inventory     the inventory showing the menu
     */
    public final void update(final OnlineProfile onlineProfile, final Inventory inventory) {
        this.items = data.getItems(onlineProfile);
        final ItemStack[] content = new ItemStack[items.length];
        //add the items if display conditions are matched
        for (int i = 0; i < items.length; i++) {
            content[i] = (items[i] == null) ? new ItemStack(Material.AIR) : items[i].generateItem(onlineProfile);
        }
        log.debug(getId().getPackage(), "Updated contents of menu '%s' for %s.".formatted(getId(), onlineProfile));
        inventory.setContents(content);
    }

    /**
     * Readds all items to the inventory.
     */
    public void update() {
        this.update(getProfile(), getInventory());
    }

    /**
     * Processes item interaction.
     *
     * @param event the event to process
     */
    @EventHandler
    @SuppressWarnings("PMD.CyclomaticComplexity")
    public void onClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof final Player player) || !player.equals(onlineProfile.getPlayer())) {
            return;
        }
        event.setCancelled(true);
        final Inventory inventory = event.getClickedInventory();
        //only continue if menu is clicked
        if (inventory == null || inventory instanceof PlayerInventory) {
            return;
        }
        final MenuItem item = this.items[event.getSlot()];
        //only continue if a displayed item was clicked
        if (item == null) {
            return;
        }
        //only continue if click type is valid
        switch (event.getClick()) {
            case SHIFT_RIGHT:
            case RIGHT:
            case SHIFT_LEFT:
            case LEFT:
            case MIDDLE:
                schedulerProvider.runTaskForEntity(player, () -> clickLogic(event, item));
                break;
            default:
                break;
        }
    }

    private void clickLogic(final InventoryClickEvent event, final MenuItem item) {
        log.debug(getId().getPackage(), "%s clicked on slot '%s' with item '%s' in menu '%s'."
                .formatted(onlineProfile, event.getSlot(), item.getId(), getId()));
        final MenuClickEvent clickEvent = new MenuClickEvent(onlineProfile, getId(), event.getSlot(), item.getId(), event.getClick());
        if (!clickEvent.callEvent()) {
            log.debug(getId().getPackage(), "Click of %s in menu '%s' was cancelled by a bukkit event listener.".formatted(onlineProfile, getId()));
            return;
        }
        //done if already closed by a 3rd party listener
        if (closed) {
            return;
        }

        final boolean close = item.onClick(onlineProfile, event.getClick());

        //check if the inventory was closed by an event (teleport event etc.)
        if (closed) {
            return;
        }

        if (this.equals(getMenu(onlineProfile))) {
            if (close) {
                this.close();
            } else {
                this.update();
            }
        }
    }

    /**
     * Clean the menu up when it gets closed and fires close actions.
     *
     * @param event the event to process
     */
    @EventHandler
    public void onClose(final InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof final Player player) || !player.equals(onlineProfile.getPlayer())) {
            return;
        }

        new MenuCloseEvent(onlineProfile, getId()).callEvent();
        log.debug(getId().getPackage(), "%s closed menu '%s'.".formatted(onlineProfile, getId()));

        HandlerList.unregisterAll(this);
        OPENED_MENUS.remove(onlineProfile.getProfileUUID());
        closed = true;

        this.data.runCloseActions(onlineProfile);
    }

    /**
     * Get the title of the opened menu.
     *
     * @return the resolved title
     */
    public Component getTitle() {
        return resolvedTitle;
    }
}
