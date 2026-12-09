package org.betonquest.betonquest.compatibility.packetevents.action;

import com.github.retrooper.packetevents.PacketEventsAPI;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.action.OnlineAction;
import org.betonquest.betonquest.compatibility.packetevents.passenger.FakeArmorStandPassenger;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Action to block all player entity movement.
 */
public class FreezeAction implements OnlineAction {

    /**
     * The plugin instance.
     */
    private final Plugin plugin;

    /**
     * The PacketEvents API instance.
     */
    private final PacketEventsAPI<?> packetEventsAPI;

    /**
     * The scheduler to unmount the passenger with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Freeze duration.
     */
    private final Argument<Number> ticks;

    /**
     * Create a new action that freezes a player.
     *
     * @param plugin            the plugin instance
     * @param packetEventsAPI   the PacketEvents API instance
     * @param schedulerProvider the scheduler to unmount the passenger with
     * @param ticks             the freeze duration
     */
    public FreezeAction(final Plugin plugin, final PacketEventsAPI<?> packetEventsAPI,
                        final SchedulerProvider schedulerProvider, final Argument<Number> ticks) {
        this.plugin = plugin;
        this.packetEventsAPI = packetEventsAPI;
        this.schedulerProvider = schedulerProvider;
        this.ticks = ticks;
    }

    @Override
    public void execute(final OnlineProfile profile) throws QuestException {
        final int ticks = this.ticks.getValue(profile).intValue();
        final Player player = profile.getPlayer();

        final FakeArmorStandPassenger armorStandPassenger = new FakeArmorStandPassenger(plugin, packetEventsAPI, player);
        armorStandPassenger.mount(player.getLocation());

        schedulerProvider.runTaskForEntity(player, armorStandPassenger::unmount, () -> { }, ticks);
    }
}
