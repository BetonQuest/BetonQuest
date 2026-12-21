package org.betonquest.betonquest.kernel.component.types;

import org.betonquest.betonquest.api.dependency.DependencyProvider;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;
import org.betonquest.betonquest.lib.dependency.component.AbstractCoreComponent;
import org.betonquest.betonquest.schedule.impl.gametime.cron.GameTimeCronScheduleFactory;
import org.betonquest.betonquest.schedule.impl.gametime.cron.GameTimeCronScheduler;
import org.betonquest.betonquest.schedule.impl.gametime.daily.GameTimeDailyScheduleFactory;
import org.betonquest.betonquest.schedule.impl.gametime.daily.GameTimeDailyScheduler;
import org.betonquest.betonquest.schedule.impl.interval.IntervalScheduleFactory;
import org.betonquest.betonquest.schedule.impl.interval.IntervalScheduler;
import org.betonquest.betonquest.schedule.impl.realtime.cron.RealtimeCronScheduleFactory;
import org.betonquest.betonquest.schedule.impl.realtime.cron.RealtimeCronScheduler;
import org.betonquest.betonquest.schedule.impl.realtime.daily.RealtimeDailyScheduleFactory;
import org.betonquest.betonquest.schedule.impl.realtime.daily.RealtimeDailyScheduler;
import org.bukkit.plugin.Plugin;

import java.util.Set;

/**
 * The {@link AbstractCoreComponent} loading schedule types.
 */
public class ScheduleTypesComponent extends AbstractCoreComponent {

    /**
     * Logger topic used by all built-in schedule types.
     */
    private static final String SCHEDULE_LOG_TOPIC = "Schedules";

    /**
     * Create a new ScheduleTypesComponent.
     */
    public ScheduleTypesComponent() {
        super();
    }

    @Override
    public Set<Class<?>> requires() {
        return Set.of(BetonQuestLoggerFactory.class, ScheduleManager.class, ScheduleRegistry.class, ActionManager.class, Plugin.class);
    }

    @Override
    protected void load(final DependencyProvider dependencyProvider) {
        final BetonQuestLoggerFactory loggerFactory = getDependency(BetonQuestLoggerFactory.class);
        final ScheduleManager scheduleManager = getDependency(ScheduleManager.class);
        final ScheduleRegistry scheduleRegistry = getDependency(ScheduleRegistry.class);
        final ActionManager actionManager = getDependency(ActionManager.class);
        final Plugin plugin = getDependency(Plugin.class);
        final GameTimeService gameTimeService = scheduleManager.gameTime();

        scheduleRegistry.register("realtime-daily", new RealtimeDailyScheduleFactory(),
                new RealtimeDailyScheduler(loggerFactory.create(RealtimeDailyScheduler.class, SCHEDULE_LOG_TOPIC), actionManager, scheduleManager)
        );
        scheduleRegistry.register("realtime-cron", new RealtimeCronScheduleFactory(),
                new RealtimeCronScheduler(loggerFactory.create(RealtimeCronScheduler.class, SCHEDULE_LOG_TOPIC), actionManager, scheduleManager)
        );
        scheduleRegistry.register("gametime-daily", new GameTimeDailyScheduleFactory(plugin),
                new GameTimeDailyScheduler(loggerFactory.create(GameTimeDailyScheduler.class, SCHEDULE_LOG_TOPIC), actionManager,
                        gameTimeService, scheduleManager)
        );
        scheduleRegistry.register("gametime-cron", new GameTimeCronScheduleFactory(plugin),
                new GameTimeCronScheduler(loggerFactory.create(GameTimeCronScheduler.class, SCHEDULE_LOG_TOPIC), actionManager,
                        gameTimeService, scheduleManager)
        );
        scheduleRegistry.register("interval", new IntervalScheduleFactory(plugin),
                new IntervalScheduler(loggerFactory.create(IntervalScheduler.class, SCHEDULE_LOG_TOPIC), actionManager, gameTimeService)
        );
    }
}
