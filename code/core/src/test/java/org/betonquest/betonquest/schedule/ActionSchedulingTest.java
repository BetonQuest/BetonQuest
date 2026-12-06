package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.config.section.multi.MultiConfiguration;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.argument.ArgumentParsers;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.schedule.ScheduleFactory;
import org.betonquest.betonquest.api.schedule.Scheduler;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.id.schedule.ScheduleIdentifierFactory;
import org.betonquest.betonquest.kernel.registry.feature.ScheduleRegistryImpl;
import org.betonquest.betonquest.lib.config.section.multi.InvalidSubConfigurationException;
import org.betonquest.betonquest.lib.config.section.multi.KeyConflictException;
import org.betonquest.betonquest.lib.config.section.multi.MultiSectionConfiguration;
import org.betonquest.betonquest.lib.instruction.section.DefaultSectionInstruction;
import org.betonquest.betonquest.logger.util.BetonQuestLoggerExtension;
import org.betonquest.betonquest.schedule.impl.BaseScheduleFactory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static org.mockito.Mockito.*;

/**
 * Tests if starting and stopping ActionScheduling works reliable and if loading Schedules works as intended.
 */
@ExtendWith(MockitoExtension.class)
@ExtendWith(BetonQuestLoggerExtension.class)
class ActionSchedulingTest {

    /**
     * Action Scheduling instance.
     */
    private ActionScheduling scheduling;

    /**
     * Registry holding all schedule types for {@link #scheduling}.
     */
    private ScheduleRegistryImpl scheduleTypes;

    @BeforeEach
    void setUp(final BetonQuestLoggerFactory loggerFactory) throws QuestException {
        scheduleTypes = new ScheduleRegistryImpl(mock(BetonQuestLogger.class));
        final QuestPackageManager packManager = mock(QuestPackageManager.class);
        final Instructions instructionApi = mock(Instructions.class);
        lenient().when(instructionApi.createSection(any(), any())).thenAnswer(onMock ->
                new DefaultSectionInstruction(mock(ArgumentParsers.class), mock(PlaceholderManager.class),
                        packManager, onMock.getArgument(0), onMock.getArgument(1), loggerFactory));
        scheduling = new ActionScheduling(mock(BetonQuestLogger.class), instructionApi,
                scheduleTypes, new ScheduleIdentifierFactory(packManager), mock(GameTimeServiceImpl.class));
    }

    @SuppressWarnings("unchecked")
    private Scheduler<?, FictiveTime> registerMockedType(final String name) {
        final Scheduler<MockedSchedule, FictiveTime> mockedScheduler = mock(Scheduler.class);
        scheduleTypes.register(name, new MockedScheduleFactory(), mockedScheduler);
        return mockedScheduler;
    }

    @SuppressWarnings("unchecked")
    private ScheduleFactory<MockedSchedule> registerSpyType(final String name, final Scheduler<MockedSchedule, FictiveTime> scheduler) {
        final ScheduleFactory<MockedSchedule> factory = spy(new MockedScheduleFactory());
        scheduleTypes.register(name, factory, scheduler);
        return factory;
    }

    private QuestPackage mockQuestPackage(final String... contentFiles) throws KeyConflictException, InvalidSubConfigurationException {
        final List<? extends ConfigurationSection> configs = Arrays.stream(contentFiles)
                .map(File::new)
                .map(YamlConfiguration::loadConfiguration)
                .toList();
        final MultiConfiguration multiConfig = new MultiSectionConfiguration(configs);
        final QuestPackage pack = mock(QuestPackage.class);
        when(pack.getConfig()).thenReturn(multiConfig);
        return pack;
    }

    @Test
    void start_all() {
        final Scheduler<?, FictiveTime> schedulerA = registerMockedType("typeA");
        final Scheduler<?, FictiveTime> schedulerB = registerMockedType("typeB");
        scheduling.startAll();
        verify(schedulerA).start();
        verify(schedulerB).start();
    }

    @Test
    void start_with_error() {
        final Scheduler<?, FictiveTime> throwingScheduler = registerMockedType("throwing");
        doThrow(RuntimeException.class).when(throwingScheduler).start();
        final List<? extends Scheduler<?, FictiveTime>> schedulers = IntStream.range(0, 10)
                .mapToObj(i -> "type" + (char) (i + 'A'))
                .map(this::registerMockedType)
                .toList();
        scheduling.startAll();
        verify(throwingScheduler).start();
        for (final Scheduler<?, FictiveTime> scheduler : schedulers) {
            verify(scheduler).start();
        }
    }

    @Test
    void stop_all() {
        final Scheduler<?, FictiveTime> schedulerA = registerMockedType("typeA");
        final Scheduler<?, FictiveTime> schedulerB = registerMockedType("typeB");
        scheduling.clear();
        verify(schedulerA).stop();
        verify(schedulerB).stop();
    }

    @Test
    void stop_with_error() {
        final Scheduler<?, FictiveTime> throwingScheduler = registerMockedType("throwing");
        doThrow(RuntimeException.class).when(throwingScheduler).stop();
        final List<? extends Scheduler<?, FictiveTime>> schedulers = IntStream.range(0, 10)
                .mapToObj(i -> "type" + (char) (i + 'A'))
                .map(this::registerMockedType)
                .toList();
        scheduling.clear();
        verify(throwingScheduler).stop();
        for (final Scheduler<?, FictiveTime> scheduler : schedulers) {
            verify(scheduler).stop();
        }
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void load() throws KeyConflictException, InvalidSubConfigurationException, QuestException {
        final Scheduler<MockedSchedule, FictiveTime> simpleScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> simpleFactory = registerSpyType("realtime-daily", simpleScheduler);
        doReturn(mock(MockedSchedule.class)).when(simpleFactory).createNewInstance(any(), any());
        final Scheduler<MockedSchedule, FictiveTime> cronScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> cronFactory = registerSpyType("realtime-cron", cronScheduler);
        doReturn(mock(MockedSchedule.class)).when(cronFactory).createNewInstance(any(), any());
        final QuestPackage pack = mockQuestPackage("src/test/resources/schedule/packageExample.yml");
        scheduling.load(pack);
        verify(simpleFactory).createNewInstance(argThat(id -> "testSimple".equals(id.get())), any());
        verify(simpleScheduler).addSchedule(any());
        verify(cronFactory).createNewInstance(argThat(id -> "testRealtime".equals(id.get())), any());
        verify(cronScheduler).addSchedule(any());
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void load_parse_exception() throws KeyConflictException, InvalidSubConfigurationException, QuestException {
        final Scheduler<MockedSchedule, FictiveTime> simpleScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> simpleFactory = registerSpyType("realtime-daily", simpleScheduler);
        final Scheduler<MockedSchedule, FictiveTime> cronScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> cronFactory = registerSpyType("realtime-cron", cronScheduler);
        final QuestPackage pack = mockQuestPackage("src/test/resources/schedule/packageExample.yml");
        doThrow(new QuestException("error parsing schedule")).when(simpleFactory).createNewInstance(any(), any());
        scheduling.load(pack);
        verify(simpleFactory).createNewInstance(argThat(id -> "testSimple".equals(id.get())), any());
        verify(simpleScheduler, never()).addSchedule(any());
        verify(cronFactory).createNewInstance(argThat(id -> "testRealtime".equals(id.get())), any());
        verify(cronScheduler).addSchedule(any());
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void load_unchecked_exception() throws KeyConflictException, InvalidSubConfigurationException, QuestException {
        final Scheduler<MockedSchedule, FictiveTime> simpleScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> simpleFactory = registerSpyType("realtime-daily", simpleScheduler);
        final Scheduler<MockedSchedule, FictiveTime> cronScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> cronFactory = registerSpyType("realtime-cron", cronScheduler);
        final QuestPackage pack = mockQuestPackage("src/test/resources/schedule/packageExample.yml");
        doThrow(new QuestException(new IllegalArgumentException())).when(simpleFactory).createNewInstance(any(), any());
        scheduling.load(pack);
        verify(simpleFactory).createNewInstance(argThat(id -> "testSimple".equals(id.get())), any());
        verify(simpleScheduler, never()).addSchedule(any());
        verify(cronFactory).createNewInstance(argThat(id -> "testRealtime".equals(id.get())), any());
        verify(cronScheduler).addSchedule(any());
    }

    @Test
    void load_no_schedules() throws KeyConflictException, InvalidSubConfigurationException, QuestException {
        final Scheduler<MockedSchedule, FictiveTime> simpleScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> simpleFactory = registerSpyType("realtime-daily", simpleScheduler);
        final Scheduler<MockedSchedule, FictiveTime> cronScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> cronFactory = registerSpyType("realtime-cron", cronScheduler);
        final QuestPackage pack = mockQuestPackage("src/test/resources/schedule/packageNoSchedules.yml");
        scheduling.load(pack);
        verify(simpleFactory, times(0)).createNewInstance(any(), any());
        verify(cronFactory, times(0)).createNewInstance(any(), any());
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void load_name_with_space() throws QuestException, KeyConflictException, InvalidSubConfigurationException {
        final Scheduler<MockedSchedule, FictiveTime> simpleScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> simpleFactory = registerSpyType("realtime-daily", simpleScheduler);
        final Scheduler<MockedSchedule, FictiveTime> cronScheduler = mock(Scheduler.class);
        final ScheduleFactory<MockedSchedule> cronFactory = registerSpyType("realtime-cron", cronScheduler);
        final QuestPackage pack = mockQuestPackage("src/test/resources/schedule/packageNameWithSpace.yml");
        scheduling.load(pack);
        verify(simpleFactory, times(0)).createNewInstance(any(), any());
        verify(cronFactory).createNewInstance(argThat(id -> "testRealtime".equals(id.get())), any());
        verify(cronScheduler).addSchedule(any());
    }

    /**
     * Class extending a schedule without any changes.
     */
    private static final class MockedSchedule extends org.betonquest.betonquest.api.schedule.AbstractSchedule {

        private MockedSchedule(final ScheduleIdentifier scheduleID, final List<ActionIdentifier> actions, final CatchupStrategy catchup) {
            super(scheduleID, actions, catchup);
        }
    }

    /**
     * Schedule Factory that works with Mocks.
     */
    private static final class MockedScheduleFactory extends BaseScheduleFactory<MockedSchedule> {

        private MockedScheduleFactory() {
            super();
        }

        @Override
        public MockedSchedule createNewInstance(final ScheduleIdentifier scheduleID, final SectionInstruction instruction) {
            return new MockedSchedule(scheduleID, List.of(), CatchupStrategy.NONE);
        }
    }

    /**
     * Fictive time class used for testing.
     */
    public record FictiveTime() {

    }
}
