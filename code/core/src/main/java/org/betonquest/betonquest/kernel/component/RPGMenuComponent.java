package org.betonquest.betonquest.kernel.component;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.bukkit.BukkitManager;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.dependency.DependencyProvider;
import org.betonquest.betonquest.api.identifier.MenuIdentifier;
import org.betonquest.betonquest.api.identifier.MenuItemIdentifier;
import org.betonquest.betonquest.api.instruction.argument.ArgumentParsers;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.reload.ReloadPhase;
import org.betonquest.betonquest.api.reload.Reloader;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.action.ActionRegistry;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.condition.ConditionRegistry;
import org.betonquest.betonquest.api.service.identifier.Identifiers;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.objective.ObjectiveRegistry;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderRegistry;
import org.betonquest.betonquest.id.menu.MenuIdentifierFactory;
import org.betonquest.betonquest.id.menu.MenuItemIdentifierFactory;
import org.betonquest.betonquest.kernel.ProcessorDataLoader;
import org.betonquest.betonquest.lib.dependency.component.AbstractCoreComponent;
import org.betonquest.betonquest.menu.RPGMenu;
import org.betonquest.betonquest.text.ParsedSectionTextCreator;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

import java.util.Set;

/**
 * The implementation of {@link AbstractCoreComponent} for {@link RPGMenu}.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class RPGMenuComponent extends AbstractCoreComponent {

    /**
     * Create a new RPGMenuComponent.
     */
    public RPGMenuComponent() {
        super();
    }

    @Override
    public Set<Class<?>> requires() {
        return Set.of(QuestPackageManager.class, BetonQuestLoggerFactory.class, ConfigAccessor.class,
                ProfileProvider.class, ArgumentParsers.class, Instructions.class, Identifiers.class,
                ParsedSectionTextCreator.class, Localizations.class, Reloader.class,
                ActionManager.class, ConditionManager.class, ProcessorDataLoader.class, BetonQuestApi.class,
                ActionRegistry.class, ConditionRegistry.class, ObjectiveRegistry.class, PlaceholderRegistry.class,
                SchedulerProvider.class);
    }

    @Override
    public Set<Class<?>> provides() {
        return Set.of(RPGMenu.class);
    }

    @Override
    protected void load(final DependencyProvider dependencyProvider) {
        final QuestPackageManager packManager = getDependency(QuestPackageManager.class);
        final BetonQuestLoggerFactory loggerFactory = getDependency(BetonQuestLoggerFactory.class);
        final BukkitManager bukkitManager = getDependency(BetonQuestApi.class).bukkit();
        final Instructions instructions = getDependency(Instructions.class);
        final Identifiers identifiers = getDependency(Identifiers.class);
        final ParsedSectionTextCreator parsedSectionTextCreator = getDependency(ParsedSectionTextCreator.class);
        final Localizations localizations = getDependency(Localizations.class);
        final ConfigAccessor config = getDependency(ConfigAccessor.class);
        final ProfileProvider profileProvider = getDependency(ProfileProvider.class);
        final ActionManager actionManager = getDependency(ActionManager.class);
        final ConditionManager conditionManager = getDependency(ConditionManager.class);
        final ActionRegistry actionRegistry = getDependency(ActionRegistry.class);
        final ConditionRegistry conditionRegistry = getDependency(ConditionRegistry.class);
        final ObjectiveRegistry objectiveRegistry = getDependency(ObjectiveRegistry.class);
        final PlaceholderRegistry placeholderRegistry = getDependency(PlaceholderRegistry.class);
        final ArgumentParsers argumentParsers = getDependency(ArgumentParsers.class);
        final Reloader reloader = getDependency(Reloader.class);
        final ProcessorDataLoader processorDataLoader = getDependency(ProcessorDataLoader.class);
        final SchedulerProvider schedulerProvider = getDependency(SchedulerProvider.class);

        final MenuIdentifierFactory menuIdentifierFactory = new MenuIdentifierFactory(packManager);
        identifiers.register(MenuIdentifier.class, menuIdentifierFactory);
        final MenuItemIdentifierFactory menuItemIdentifierFactory = new MenuItemIdentifierFactory(packManager);
        identifiers.register(MenuItemIdentifier.class, menuItemIdentifierFactory);
        final RPGMenu rpgMenu = new RPGMenu(loggerFactory.create(RPGMenu.class), loggerFactory, bukkitManager, instructions, config,
                localizations, parsedSectionTextCreator, profileProvider, argumentParsers,
                menuIdentifierFactory, menuItemIdentifierFactory, actionRegistry, conditionRegistry,
                objectiveRegistry, placeholderRegistry, actionManager, conditionManager, schedulerProvider);

        dependencyProvider.take(RPGMenu.class, rpgMenu);
        reloader.register(ReloadPhase.PROFILES, rpgMenu::syncCommands);

        processorDataLoader.addProcessor(rpgMenu.getMenuProcessor());
        processorDataLoader.addProcessor(rpgMenu.getMenuItemProcessor());
    }
}
