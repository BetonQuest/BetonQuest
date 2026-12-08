package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.schedule.impl.gametime.daily.GameTimeDailyScheduleFactory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTimeScheduleFactoryTest {

    @Test
    void rejects_epoch_when_not_supported() {
        final ConfigurationSection section = mock(ConfigurationSection.class);
        when(section.contains("epoch")).thenReturn(true);
        final SectionInstruction instruction = mock(SectionInstruction.class);
        when(instruction.getSection()).thenReturn(section);

        final GameTimeDailyScheduleFactory factory = new GameTimeDailyScheduleFactory(mock(Plugin.class));

        final QuestException exception = assertThrows(QuestException.class,
                () -> factory.createNewInstance(mock(ScheduleIdentifier.class), instruction),
                "Daily schedules must reject the epoch option");

        assertEquals("The epoch option is not supported for this game-time schedule type", exception.getMessage(),
                "The error should explain that epochs do not apply to daily schedules");
    }
}
