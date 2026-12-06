package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.common.function.QuestConsumer;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageCache;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests persistent arbitrary state for individual schedules.
 */
@ExtendWith(MockitoExtension.class)
class ScheduleManagerStateTest {

    /**
     * Manager whose persistent state is tested.
     */
    private ScheduleManagerImpl scheduleManager;

    /**
     * Package holding the cache under test.
     */
    @Mock
    private QuestPackage questPackage;

    /**
     * Package cache used to persist schedule state.
     */
    @Mock
    private QuestPackageCache packageCache;

    /**
     * Identifier whose state is read and written.
     */
    @Mock
    private ScheduleIdentifier scheduleIdentifier;

    /* default */
    ScheduleManagerStateTest() {
    }

    @BeforeEach
    void setUp() {
        scheduleManager = new ScheduleManagerImpl(mock(ScheduleRegistry.class), mock(ActionScheduling.class), mock(GameTimeService.class));
        lenient().when(scheduleIdentifier.getPackage()).thenReturn(questPackage);
        lenient().when(questPackage.getCache()).thenReturn(packageCache);
    }

    @Test
    void reads_schedule_state() {
        final ConfigurationSection section = mock(ConfigurationSection.class);
        when(scheduleIdentifier.get()).thenReturn("testState");
        when(packageCache.read("schedules")).thenReturn(Optional.of(section));
        when(section.getString("testState.state.custom-key")).thenReturn("value");

        assertEquals(Optional.of("value"), scheduleManager.getState(scheduleIdentifier, "custom-key"),
                "A schedule state value should be read by its key");
    }

    @Test
    @SuppressWarnings("unchecked")
    void writes_schedule_state() throws QuestException {
        when(scheduleIdentifier.get()).thenReturn("testState");
        scheduleManager.setState(scheduleIdentifier, "custom-key", "value");

        final ArgumentCaptor<QuestConsumer<ConfigurationSection>> captor = ArgumentCaptor.forClass(QuestConsumer.class);
        verify(packageCache).write(eq("schedules"), captor.capture());
        final ConfigurationSection section = mock(ConfigurationSection.class);
        captor.getValue().accept(section);
        verify(section).set("testState.state.custom-key", "value");
    }

    @Test
    @SuppressWarnings("unchecked")
    void removes_schedule_state() throws QuestException {
        when(scheduleIdentifier.get()).thenReturn("testState");
        scheduleManager.removeState(scheduleIdentifier, "custom-key");

        final ArgumentCaptor<QuestConsumer<ConfigurationSection>> captor = ArgumentCaptor.forClass(QuestConsumer.class);
        verify(packageCache).write(eq("schedules"), captor.capture());
        final ConfigurationSection section = mock(ConfigurationSection.class);
        captor.getValue().accept(section);
        verify(section).set("testState.state.custom-key", null);
    }
}
