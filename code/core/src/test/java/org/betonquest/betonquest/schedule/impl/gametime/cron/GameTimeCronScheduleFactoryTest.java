package org.betonquest.betonquest.schedule.impl.gametime.cron;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTimeCronScheduleFactoryTest {

    @Test
    void creates_reboot_schedule() throws Exception {
        final ConfigurationSection section = mock(ConfigurationSection.class);
        when(section.getString("time")).thenReturn("@reboot");
        when(section.getString("world")).thenReturn("world");
        when(section.getString("source", "minecraft")).thenReturn("minecraft");
        when(section.getString("epoch", "0000-01-01")).thenReturn("0000-01-01");
        when(section.getString("catchup")).thenReturn("NONE");
        when(section.contains("epoch")).thenReturn(false);

        final World world = mock(World.class);
        final Server server = mock(Server.class);
        when(server.getWorld("world")).thenReturn(world);
        final Plugin plugin = mock(Plugin.class);
        when(plugin.getServer()).thenReturn(server);

        final ActionIdentifier action = mock(ActionIdentifier.class);
        final SectionInstruction instruction = mock(SectionInstruction.class, RETURNS_DEEP_STUBS);
        when(instruction.getSection()).thenReturn(section);
        when(instruction.read().value("actions").identifier(ActionIdentifier.class).list().get().getValue(null))
                .thenReturn(List.of(action));
        when(instruction.read().value("skip").string().list().getOptional(List.of()).getValue(null)).thenReturn(List.of());

        final GameTimeCronSchedule schedule = new GameTimeCronScheduleFactory(plugin)
                .createNewInstance(mock(ScheduleIdentifier.class), instruction);

        assertTrue(schedule.shouldRunOnReboot(), "The factory should accept the @reboot expression");
    }
}
