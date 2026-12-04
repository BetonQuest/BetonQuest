package org.betonquest.betonquest.conversation;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

/**
 * Base of all chat conversation outputs.
 */
@SuppressWarnings({"PMD.CommentRequired", "JavadocVariable"})
public abstract class ChatConvIO implements ConversationIO, Listener {

    protected final Conversation conv;

    protected final OnlineProfile onlineProfile;

    protected final ConversationColors colors;

    private final BetonQuestLogger log;

    private final ConfigAccessor config;

    private final Plugin plugin;

    protected final SchedulerProvider schedulerProvider;

    private final Localizations localizations;

    private final double maxNpcDistance;

    protected Map<Integer, Component> options;

    protected int optionsCount;

    protected Component npcText;

    protected Component npcName;

    /**
     * Creates a new ChatConvIO instance.
     *
     * @param log               the logger that will be used for logging
     * @param config            the plugin configuration accessor
     * @param plugin            the plugin instance
     * @param schedulerProvider the scheduler provider for scheduling tasks
     * @param localizations     the Localizations instance
     * @param conv              the conversation this IO is part of
     * @param onlineProfile     the online profile of the player participating in the conversation
     * @param colors            the colors used in the conversation
     */
    @SuppressWarnings("NullAway.Init")
    public ChatConvIO(final BetonQuestLogger log, final ConfigAccessor config, final Plugin plugin,
                      final SchedulerProvider schedulerProvider, final Localizations localizations,
                      final Conversation conv, final OnlineProfile onlineProfile, final ConversationColors colors) {
        this.log = log;
        this.config = config;
        this.plugin = plugin;
        this.schedulerProvider = schedulerProvider;
        this.localizations = localizations;
        this.options = new HashMap<>();
        this.conv = conv;
        this.onlineProfile = onlineProfile;
        this.colors = colors;
        this.maxNpcDistance = config.getDouble("conversation.stop.distance");
    }

    @Override
    public void begin() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Handles the player's movement during a conversation.
     *
     * @param event the PlayerMoveEvent triggered by the player
     */
    @EventHandler(ignoreCancelled = true)
    public void onWalkAway(final PlayerMoveEvent event) {
        if (!event.getPlayer().equals(onlineProfile.getPlayer())) {
            return;
        }
        if (!event.getTo().getWorld().equals(conv.getCenter().getWorld()) || event.getTo()
                .distance(conv.getCenter()) > maxNpcDistance) {
            if (conv.isMovementBlock() || !conv.state.isStarted()) {
                moveBack(event);
            } else {
                conv.endConversation();
            }
        }
    }

    /**
     * Teleports the player asynchronously, logging failures.
     *
     * @param player   the player to teleport
     * @param location the target location
     */
    private void teleportPlayer(final Player player, final Location location) {
        schedulerProvider.teleportAsync(player, location).exceptionally(throwable -> {
            log.warn(conv.getPackage(), "Failed to teleport player back: %s".formatted(throwable.getMessage()), throwable);
            return false;
        });
    }

    /**
     * Moves the player back a few blocks in the conversation's center
     * direction.
     *
     * @param event PlayerMoveEvent event, for extracting the necessary data
     */
    private void moveBack(final PlayerMoveEvent event) {
        if (!event.getTo().getWorld().equals(conv.getCenter().getWorld()) || event.getTo()
                .distance(conv.getCenter()) > maxNpcDistance * 2) {
            teleportPlayer(event.getPlayer(), conv.getCenter());
            return;
        }
        final float yaw = event.getTo().getYaw();
        final float pitch = event.getTo().getPitch();
        Vector vector = new Vector(conv.getCenter().getX() - event.getTo().getX(),
                conv.getCenter().getY() - event.getTo().getY(), conv.getCenter().getZ() - event.getTo().getZ());
        vector = vector.multiply(1 / vector.length());
        final Location newLocation = event.getTo().clone();
        newLocation.add(vector);
        newLocation.setPitch(pitch);
        newLocation.setYaw(yaw);
        teleportPlayer(event.getPlayer(), newLocation);
        if (config.getBoolean("conversation.stop.notify")) {
            try {
                conv.sendMessage(localizations.getMessage(onlineProfile, "pullback"));
            } catch (final QuestException e) {
                log.warn(conv.getPackage(), "Failed to get pullback message: %s".formatted(e.getMessage()), e);
            }
        }
    }

    /**
     * Handles the player's reply in the chat conversation.
     *
     * @param event the AsyncPlayerChatEvent triggered by the player
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onReply(final AsyncPlayerChatEvent event) {
        if (!event.getPlayer().equals(onlineProfile.getPlayer())) {
            return;
        }
        final String message = event.getMessage().trim();
        try {
            final int answerIndex = Integer.parseInt(message);
            final Component answer = options.get(answerIndex);
            if (answer != null) {
                conv.sendMessage(colors.getAnswer().append(colors.getPlayer().append(Component.text(onlineProfile.getPlayer().getName())))
                        .append(Component.text(": ")).append(answer));
                conv.passPlayerAnswer(answerIndex);
                event.setCancelled(true);
                return;
            }
            log.debug(conv.getPackage(), "Invalid answer from player: '%s'.".formatted(message));
        } catch (final NumberFormatException e) {
            log.debug(conv.getPackage(), "Invalid answer from player: '%s'.".formatted(message), e);
        }
        schedulerProvider.runTaskForEntity(onlineProfile.getPlayer(), this::display);
    }

    @Override
    public void setNpcResponse(final Component npcName, final Component response) {
        this.npcName = npcName;
        this.npcText = response;
    }

    @Override
    public void addPlayerOption(final Component option, final ConfigurationSection properties) {
        optionsCount++;
        options.put(optionsCount, option);
    }

    @Override
    public void display() {
        if (Component.empty().equals(npcText) && options.isEmpty()) {
            end(() -> {
            });
            return;
        }

        conv.sendMessage(colors.getText().append(colors.getNpc().append(npcName)).append(Component.text(": ")).append(npcText));
    }

    @Override
    public void clear() {
        optionsCount = 0;
        options.clear();
        npcText = Component.empty();
    }

    @Override
    public void end(final Runnable callback) {
        HandlerList.unregisterAll(this);
        callback.run();
    }
}
