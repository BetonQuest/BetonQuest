package org.betonquest.betonquest.api.quest.objective.service;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.event.BukkitEventService;
import org.betonquest.betonquest.api.bukkit.event.EventServiceSubscriber;
import org.betonquest.betonquest.api.bukkit.event.PlayerObjectiveChangeEvent;
import org.betonquest.betonquest.api.common.function.QuestBiFunction;
import org.betonquest.betonquest.api.identifier.ObjectiveIdentifier;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.logger.QuestExceptionHandler;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.objective.ObjectiveState;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.kernel.processor.quest.ActionProcessor;
import org.betonquest.betonquest.kernel.processor.quest.ConditionProcessor;
import org.betonquest.betonquest.lib.bukkit.event.DefaultBukkitEventService;
import org.betonquest.betonquest.lib.logger.DefaultQuestExceptionHandler;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The default implementation of the {@link ObjectiveServiceProvider}.
 */
@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.TooManyMethods"})
public class DefaultObjectiveServiceProvider implements ObjectiveServiceProvider {

    /**
     * The debug message logged after subscribing to an event.
     */
    private static final String SUBSCRIBED_MESSAGE = "Subscribed to event '%s' with priority '%s' and ignoreCancelled '%s'.";

    /**
     * The event service to register events with.
     */
    private final BukkitEventService eventService;

    /**
     * The profile provider to get the profile of a player.
     */
    private final ProfileProvider profileProvider;

    /**
     * The processors to process actions.
     */
    private final ActionProcessor actionProcessor;

    /**
     * The processors to process conditions.
     */
    private final ConditionProcessor conditionProcessor;

    /**
     * The logger for this service.
     */
    private final BetonQuestLogger logger;

    /**
     * The logger factory to inject into other services.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The instruction api to use.
     */
    private final Instructions instructionApi;

    /**
     * The scheduler provider to determine the current thread.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The map holding the objectives service data.
     */
    private final Map<ObjectiveIdentifier, DefaultObjectiveService> services;

    /**
     * Sole constructor. Creates an objective event service on top of a {@link BukkitEventService}.
     *
     * @param plugin             the plugin instance
     * @param conditionProcessor the condition processor
     * @param actionProcessor    the action processor
     * @param loggerFactory      the logger factory
     * @param profileProvider    the profile provider
     * @param instructionApi     the instruction api
     * @param schedulerProvider  the scheduler provider to determine the current thread
     */
    public DefaultObjectiveServiceProvider(final Plugin plugin, final ConditionProcessor conditionProcessor, final ActionProcessor actionProcessor,
                                           final BetonQuestLoggerFactory loggerFactory, final ProfileProvider profileProvider,
                                           final Instructions instructionApi,
                                           final SchedulerProvider schedulerProvider) {
        this.eventService = new DefaultBukkitEventService(plugin, loggerFactory);
        this.loggerFactory = loggerFactory;
        this.instructionApi = instructionApi;
        this.logger = this.loggerFactory.create(DefaultObjectiveServiceProvider.class);
        this.profileProvider = profileProvider;
        this.actionProcessor = actionProcessor;
        this.conditionProcessor = conditionProcessor;
        this.schedulerProvider = schedulerProvider;
        this.services = new HashMap<>();
    }

    @Override
    public void clear() {
        eventService.unsubscribeAll();
        services.clear();
    }

    @Override
    public ObjectiveService getFactoryService(final ObjectiveIdentifier objectiveID) throws QuestException {
        if (services.containsKey(objectiveID)) {
            return services.get(objectiveID);
        }
        final Instruction objectiveInstruction = instructionApi.create(objectiveID, objectiveID.readRawInstruction());
        final DefaultObjectiveService service = new DefaultObjectiveService(objectiveID, actionProcessor,
                conditionProcessor, this, loggerFactory, profileProvider, objectiveInstruction, schedulerProvider);
        services.put(objectiveID, service);
        return service;
    }

    @Override
    public <T extends Event> EventServiceSubscriptionBuilder<T> request(final Class<T> eventClass) {
        return new DefaultEventServiceSubscriptionBuilder<>(this, eventClass);
    }

    @Override
    @SuppressWarnings("PMD.AvoidSynchronizedStatement")
    public void stop(final ObjectiveIdentifier objectiveID, final Profile profile, final ObjectiveState newState) throws QuestException {
        synchronized (this) {
            getFactoryService(objectiveID).getData().remove(profile);
            runObjectiveChangeEvent(objectiveID, profile, ObjectiveState.ACTIVE, newState);
        }
    }

    @Override
    @SuppressWarnings("PMD.AvoidSynchronizedStatement")
    public void start(final ObjectiveIdentifier objectiveID, final Profile profile, final String instructionString, final ObjectiveState previousState) throws QuestException {
        synchronized (this) {
            getFactoryService(objectiveID).getData().put(profile, instructionString);
            runObjectiveChangeEvent(objectiveID, profile, previousState, ObjectiveState.ACTIVE);
        }
    }

    @Override
    public <T extends Event> void subscribe(final ObjectiveIdentifier objectiveID, final Class<T> eventClass, final NonProfileEventHandler<T> handler,
                                            final EventPriority priority, final boolean ignoreCancelled, final boolean ignoreConditions) throws QuestException {
        if (!eventService.require(eventClass, priority)) {
            throw new QuestException("Could not subscribe to event '%s' for objective '%s'".formatted(eventClass.getSimpleName(), objectiveID));
        }
        final EventServiceSubscriber<T> subscriber = subNonProfile(objectiveID, handler, ignoreConditions);
        final EventServiceSubscriber<T> exceptionHandled = exceptionHandled(objectiveID, eventClass, subscriber);
        eventService.subscribe(eventClass, priority, ignoreCancelled, exceptionHandled);
        logger.debug(objectiveID.getPackage(), SUBSCRIBED_MESSAGE.formatted(eventClass.getSimpleName(), priority.name(), ignoreCancelled));
    }

    @Override
    public <T extends Event> void subscribe(final ObjectiveIdentifier objectiveID, final Class<T> eventClass, final ProfileEventHandler<T> handler,
                                            final QuestBiFunction<ProfileProvider, T, Optional<Profile>> profileExtractor,
                                            final EventPriority priority, final boolean ignoreCancelled, final boolean ignoreConditions) throws QuestException {
        if (!eventService.require(eventClass, priority)) {
            throw new QuestException("Could not subscribe to event '%s' for objective '%s'".formatted(eventClass.getSimpleName(), objectiveID.getFull()));
        }
        final EventServiceSubscriber<T> subscriber = subOffline(objectiveID, handler, profileExtractor, ignoreConditions);
        final EventServiceSubscriber<T> exceptionHandled = exceptionHandled(objectiveID, eventClass, subscriber);
        eventService.subscribe(eventClass, priority, ignoreCancelled, exceptionHandled);
        logger.debug(objectiveID.getPackage(), SUBSCRIBED_MESSAGE.formatted(eventClass.getSimpleName(), priority.name(), ignoreCancelled));
    }

    @Override
    public <T extends Event> void subscribe(final ObjectiveIdentifier objectiveID, final Class<T> eventClass,
                                            final OnlineProfileEventHandler<T> handler,
                                            final QuestBiFunction<ProfileProvider, T, Optional<Profile>> profileExtractor,
                                            final EventPriority priority, final boolean ignoreCancelled, final boolean ignoreConditions) throws QuestException {
        if (!eventService.require(eventClass, priority)) {
            throw new QuestException("Could not subscribe to event '%s' for objective '%s'".formatted(eventClass.getSimpleName(), objectiveID.getFull()));
        }
        final EventServiceSubscriber<T> subscriber = subOnline(objectiveID, handler, profileExtractor, ignoreConditions);
        final EventServiceSubscriber<T> exceptionHandled = exceptionHandled(objectiveID, eventClass, subscriber);
        eventService.subscribe(eventClass, priority, ignoreCancelled, exceptionHandled);
        logger.debug(objectiveID.getPackage(), SUBSCRIBED_MESSAGE.formatted(eventClass.getSimpleName(), priority.name(), ignoreCancelled));
    }

    private void runObjectiveChangeEvent(final ObjectiveIdentifier objectiveID, final Profile profile, final ObjectiveState previousState, final ObjectiveState newState) {
        final boolean isAsync = !schedulerProvider.isPrimaryThread();
        new PlayerObjectiveChangeEvent(profile, isAsync, objectiveID, newState, previousState).callEvent();
    }

    private <T extends Event> EventServiceSubscriber<T> exceptionHandled(final ObjectiveIdentifier objectiveID, final Class<T> eventClass,
                                                                         final EventServiceSubscriber<T> subscriber) {
        final QuestExceptionHandler exceptionHandler = new DefaultQuestExceptionHandler(objectiveID.getPackage(), logger, objectiveID.getFull(), eventClass.getSimpleName());
        return (event, priority) -> exceptionHandler.handle(() -> subscriber.call(event, priority));
    }

    private <T extends Event> EventServiceSubscriber<T> subNonProfile(final ObjectiveIdentifier objectiveID, final NonProfileEventHandler<T> eventHandler,
                                                                      final boolean ignoreConditions) {
        return (event, priority) -> {
            final ObjectiveService service = getFactoryService(objectiveID);
            if (ignoreConditions || service.checkConditions(null)) {
                eventHandler.handle(event);
            }
        };
    }

    private <T extends Event> EventServiceSubscriber<T> subOnline(final ObjectiveIdentifier objectiveID, final OnlineProfileEventHandler<T> handler,
                                                                  final QuestBiFunction<ProfileProvider, T, Optional<Profile>> profileExtractor,
                                                                  final boolean ignoreConditions) {
        return (event, prio) -> {
            final Optional<Profile> profile = profileExtractor.apply(profileProvider, event);
            if (profile.isEmpty()) {
                return;
            }
            final Optional<OnlineProfile> onlineProfile = profile.get().getOnlineProfile();
            if (onlineProfile.isEmpty()) {
                return;
            }
            final ObjectiveService service = getFactoryService(objectiveID);
            final OnlineProfile executingProfile = onlineProfile.get();
            if (service.containsProfile(executingProfile) && (ignoreConditions || service.checkConditions(executingProfile))) {
                handler.handle(event, executingProfile);
            }
        };
    }

    private <T extends Event> EventServiceSubscriber<T> subOffline(final ObjectiveIdentifier objectiveID, final ProfileEventHandler<T> handler,
                                                                   final QuestBiFunction<ProfileProvider, T, Optional<Profile>> profileExtractor,
                                                                   final boolean ignoreConditions) {
        return (event, prio) -> {
            final Optional<Profile> profile = profileExtractor.apply(profileProvider, event);
            if (profile.isEmpty()) {
                return;
            }
            final ObjectiveService service = getFactoryService(objectiveID);
            final Profile executingProfile = profile.get();
            if (service.containsProfile(executingProfile) && (ignoreConditions || service.checkConditions(executingProfile))) {
                handler.handle(event, executingProfile);
            }
        };
    }
}
