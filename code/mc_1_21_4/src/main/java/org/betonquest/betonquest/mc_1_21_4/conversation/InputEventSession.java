package org.betonquest.betonquest.mc_1_21_4.conversation;

import org.betonquest.betonquest.conversation.menu.input.ConversationAction;
import org.betonquest.betonquest.conversation.menu.input.ConversationSession;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.HorseJumpEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.plugin.Plugin;

import java.util.Set;

/**
 * Conversation Session that works on a {@link PlayerInputEvent}.
 */
@SuppressWarnings("UnstableApiUsage")
public class InputEventSession implements ConversationSession, Listener {

    /**
     * Key for modifiers while in the conversation.
     */
    private static final NamespacedKey ATTRIBUTE_KEY = new NamespacedKey("betonquest", "menu_conv_io");

    /**
     * Attributes to set to 0 while in the conversation.
     */
    private static final Set<Attribute> ATTRIBUTES = Set.of(Attribute.MOVEMENT_SPEED, Attribute.JUMP_STRENGTH);

    /**
     * Attribute Modifier that multiplies the total value with 0.
     */
    private static final AttributeModifier TO_ZERO_MODIFIER = new AttributeModifier(ATTRIBUTE_KEY,
            -1, AttributeModifier.Operation.MULTIPLY_SCALAR_1);

    /**
     * Plugin instance to run tasks.
     */
    private final Plugin plugin;

    /**
     * Scheduler to schedule the reset and listener cleanup with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Player of the session.
     */
    private final Player player;

    /**
     * The conversation action to call.
     */
    private final ConversationAction action;

    /**
     * The player should get their speed set to 0.
     */
    private final boolean setSpeed;

    /**
     * If the {@link Player#getWalkSpeed()} and {@link Player#getFlySpeed()} should set instead when {@link #setSpeed}.
     */
    private final boolean baseSpeed;

    /**
     * Separate listener to prevent unmounting.
     */
    private final Listener unmount;

    /**
     * Walk speed to reset to.
     */
    private float oldWalkSpeed;

    /**
     * Fly speed to reset to.
     */
    private float oldFlySpeed;

    /**
     * Creates a new Conversation Input Session based on the {@link PlayerInputEvent}.
     *
     * @param plugin            the plugin to register listeners with
     * @param schedulerProvider the scheduler to schedule the reset and listener cleanup with
     * @param player            the player of the session
     * @param action            the conversation action to call on input
     * @param setSpeed          the player should get their speed set to 0 instead just cancelling moves
     * @param baseSpeed         whether the {@link Player#getWalkSpeed()} and {@link Player#getFlySpeed()} should be set
     *                          instead of modifying the {@link Attribute#MOVEMENT_SPEED}
     */
    public InputEventSession(final Plugin plugin, final SchedulerProvider schedulerProvider, final Player player,
                             final ConversationAction action, final boolean setSpeed, final boolean baseSpeed) {
        this.plugin = plugin;
        this.schedulerProvider = schedulerProvider;
        this.player = player;
        this.action = action;
        this.setSpeed = setSpeed;
        this.baseSpeed = baseSpeed;
        this.unmount = new Unmount();
    }

    @SuppressWarnings({"PMD.CognitiveComplexity", "PMD.CyclomaticComplexity"})
    @Override
    public void begin() {
        if (setSpeed) {
            for (final Attribute attribute : ATTRIBUTES) {
                if (baseSpeed && attribute == Attribute.MOVEMENT_SPEED) {
                    oldWalkSpeed = player.getWalkSpeed();
                    oldFlySpeed = player.getFlySpeed();
                    player.setWalkSpeed(0);
                    player.setFlySpeed(0);
                    continue;
                }
                final AttributeInstance attributeInstance = player.getAttribute(attribute);
                if (attributeInstance != null && attributeInstance.getModifier(ATTRIBUTE_KEY) == null) {
                    attributeInstance.addTransientModifier(TO_ZERO_MODIFIER);
                }
            }
        }

        if (player.getVehicle() instanceof final Attributable vehicle) {
            for (final Attribute attribute : ATTRIBUTES) {
                final AttributeInstance attributeInstance = vehicle.getAttribute(attribute);
                if (attributeInstance != null && attributeInstance.getModifier(ATTRIBUTE_KEY) == null) {
                    attributeInstance.addTransientModifier(TO_ZERO_MODIFIER);
                }
            }
        }

        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getPluginManager().registerEvents(unmount, plugin);
    }

    @Override
    public void end() {
        if (schedulerProvider.isPrimaryThread()) {
            endReset();
        } else {
            schedulerProvider.runTaskForEntity(player, this::endReset);
        }
        HandlerList.unregisterAll(this);
        schedulerProvider.runTaskForEntity(player, () -> HandlerList.unregisterAll(unmount), () -> { }, 20);
    }

    private void endReset() {
        if (baseSpeed) {
            player.setWalkSpeed(oldWalkSpeed);
            player.setFlySpeed(oldFlySpeed);
        }
        for (final Attribute attribute : ATTRIBUTES) {
            final AttributeInstance attributeInstance = player.getAttribute(attribute);
            if (attributeInstance != null) {
                attributeInstance.removeModifier(ATTRIBUTE_KEY);
            }
        }

        if (player.getVehicle() instanceof final Attributable vehicle) {
            for (final Attribute attribute : ATTRIBUTES) {
                final AttributeInstance attributeInstance = vehicle.getAttribute(attribute);
                if (attributeInstance != null) {
                    attributeInstance.removeModifier(ATTRIBUTE_KEY);
                }
            }
        }
    }

    /**
     * Processes the conversation on movement input.
     *
     * @param event the input event
     */
    @EventHandler
    public void onInput(final PlayerInputEvent event) {
        if (!event.getPlayer().equals(player)) {
            return;
        }
        final Input input = event.getInput();
        if (input.isSneak()) {
            action.unmount();
        }
        if (input.isJump()) {
            action.jump();
        }
        if (input.isForward()) {
            action.forward();
        }
        if (input.isBackward()) {
            action.back();
        }
        if (input.isLeft()) {
            action.left();
        }
        if (input.isRight()) {
            action.right();
        }
    }

    /**
     * Prevents jumping on option selection.
     * <p>
     * This only prevents it on the server side, not the own client.
     *
     * @param event the event
     */
    @EventHandler
    public void onJump(final HorseJumpEvent event) {
        if (event.getEntity().getPassengers().contains(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * Prevents moving when the speed is not set to zero or in creative fly mode.
     *
     * @param event the event
     */
    @EventHandler
    public void onMove(final PlayerMoveEvent event) {
        final Player eventPlayer = event.getPlayer();
        if (setSpeed && !eventPlayer.isFlying()) {
            return;
        }
        if (event.hasChangedPosition() && eventPlayer.equals(player)) {
            event.setCancelled(true);
        }
    }

    /**
     * Listener to prevent unmounting in a conversation via {@link Input#isSneak()}.
     * <p>
     * It needs to be unregistered delayed to prevent holding the key for a short time unmounting the player.
     */
    public final class Unmount implements Listener {

        private Unmount() {
        }

        /**
         * Prevents dismounting the ridden vehicle.
         *
         * @param event the event
         */
        @EventHandler
        public void onExit(final VehicleExitEvent event) {
            if (event.getExited().equals(player)) {
                event.setCancelled(true);
            }
        }

        /**
         * End this listener when player gets teleported.
         * If one would not end this listener the player would stay on the mount without being teleported.
         *
         * @param event the event
         */
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        public void onTeleport(final PlayerTeleportEvent event) {
            if (event.getPlayer().equals(player)) {
                HandlerList.unregisterAll(this);
            }
        }
    }
}
