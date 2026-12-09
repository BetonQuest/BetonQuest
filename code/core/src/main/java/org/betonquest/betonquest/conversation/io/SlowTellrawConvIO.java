package org.betonquest.betonquest.conversation.io;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.common.component.FixedComponentLineWrapper;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.conversation.Conversation;
import org.betonquest.betonquest.conversation.ConversationColors;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A conversation input/output that displays messages using the tellraw command with a delay between messages.
 * This allows for a more natural conversation flow, simulating a slower response time.
 */
public class SlowTellrawConvIO extends TellrawConvIO {

    /**
     * The delay in ticks between messages sent in the conversation.
     */
    private final int messageDelay;

    /**
     * The component line wrapper used for the conversation.
     */
    private final FixedComponentLineWrapper componentLineWrapper;

    /**
     * The list of lines to print in the conversation.
     */
    private final List<Component> linesToPrint = new ArrayList<>();

    /**
     * Whether the player can reply to the conversation, disabled while the NPC is talking, enabled when options are displayed.
     */
    private final AtomicBoolean canReply;

    /**
     * Creates a new SlowTellrawConvIO instance.
     *
     * @param log                  the logger that will be used for logging
     * @param config               the plugin configuration accessor
     * @param plugin               the plugin instance
     * @param schedulerProvider    the scheduler provider for scheduling tasks
     * @param localizations        the Localizations instance
     * @param conv                 the conversation this IO is part of
     * @param onlineProfile        the online profile of the player participating in the conversation
     * @param messageDelay         the delay in ticks between messages sent in the conversation
     * @param componentLineWrapper the component line wrapper used for formatting conversation messages
     * @param colors               the colors used in the conversation
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public SlowTellrawConvIO(final BetonQuestLogger log, final ConfigAccessor config, final Plugin plugin,
                             final SchedulerProvider schedulerProvider, final Localizations localizations,
                             final Conversation conv, final OnlineProfile onlineProfile, final int messageDelay,
                             final FixedComponentLineWrapper componentLineWrapper, final ConversationColors colors) {
        super(log, config, plugin, schedulerProvider, localizations, conv, onlineProfile, colors);
        this.componentLineWrapper = componentLineWrapper;
        this.messageDelay = messageDelay;
        this.canReply = new AtomicBoolean();
    }

    /**
     * If canReply is false, we ignore the event, otherwise handle it as normal.
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    @Override
    public void onReply(final AsyncPlayerChatEvent event) {
        if (!canReply.get()) {
            return;
        }
        super.onReply(event);
    }

    @Override
    public void display() {
        if (Component.empty().equals(npcText)) {
            if (options.isEmpty()) {
                end(() -> {
                });
                return;
            }
            throw new IllegalStateException("NPC text must be set before displaying options");
        }
        canReply.set(false);

        linesToPrint.addAll(new ArrayList<>(componentLineWrapper.splitWidth(colors.getText()
                .append(colors.getNpc().append(npcName)).append(Component.text(": ")).append(npcText))));

        final AtomicReference<ScheduledTaskHandle> handle = new AtomicReference<>();
        handle.set(schedulerProvider.runTaskTimerForEntity(onlineProfile.getPlayer(), () -> {
            if (linesToPrint.isEmpty()) {
                displayText();
                canReply.set(true);
                handle.get().cancel();
                return;
            }
            conv.sendMessage(linesToPrint.remove(0));
        }, () -> canReply.set(true), 0L, messageDelay));
    }

    @Override
    public void end(final Runnable callback) {
        if (canReply.get()) {
            super.end(callback);
        } else {
            final AtomicReference<ScheduledTaskHandle> handle = new AtomicReference<>();
            handle.set(schedulerProvider.runTaskTimerForEntity(onlineProfile.getPlayer(), () -> {
                if (canReply.get()) {
                    SlowTellrawConvIO.super.end(callback);
                    handle.get().cancel();
                }
            }, () -> {
            }, 1L, 1L));
        }
    }
}
