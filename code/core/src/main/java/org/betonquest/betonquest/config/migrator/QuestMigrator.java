package org.betonquest.betonquest.config.migrator;

import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.version.Version;
import org.betonquest.betonquest.config.migrator.from1to2.AuraSkillsRename;
import org.betonquest.betonquest.config.migrator.from1to2.EffectLib;
import org.betonquest.betonquest.config.migrator.from1to2.EventScheduling;
import org.betonquest.betonquest.config.migrator.from1to2.FabledRename;
import org.betonquest.betonquest.config.migrator.from1to2.MmoUpdates;
import org.betonquest.betonquest.config.migrator.from1to2.NpcHolograms;
import org.betonquest.betonquest.config.migrator.from1to2.PackageSection;
import org.betonquest.betonquest.config.migrator.from1to2.RemoveEntity;
import org.betonquest.betonquest.config.migrator.from1to2.RideUpdates;
import org.betonquest.betonquest.config.migrator.from2to3.AddSimpleTypeToQuestItem;
import org.betonquest.betonquest.config.migrator.from2to3.AutoOnceObjective;
import org.betonquest.betonquest.config.migrator.from2to3.BurnDurationArgumentName;
import org.betonquest.betonquest.config.migrator.from2to3.CheckConditionMigrator;
import org.betonquest.betonquest.config.migrator.from2to3.ChestGiveDropFlag;
import org.betonquest.betonquest.config.migrator.from2to3.DeleteEffectAny;
import org.betonquest.betonquest.config.migrator.from2to3.DynamicHologramTopLine;
import org.betonquest.betonquest.config.migrator.from2to3.EffectLibParticleRename;
import org.betonquest.betonquest.config.migrator.from2to3.EventsToActionsRename;
import org.betonquest.betonquest.config.migrator.from2to3.FolderTimeUnit;
import org.betonquest.betonquest.config.migrator.from2to3.HeadOwnerMigrator;
import org.betonquest.betonquest.config.migrator.from2to3.LanguageRename;
import org.betonquest.betonquest.config.migrator.from2to3.ListNamesRenameToPlural;
import org.betonquest.betonquest.config.migrator.from2to3.MathToFunction;
import org.betonquest.betonquest.config.migrator.from2to3.MoonPhaseRename;
import org.betonquest.betonquest.config.migrator.from2to3.MoveMenuItems;
import org.betonquest.betonquest.config.migrator.from2to3.NpcEventsRename;
import org.betonquest.betonquest.config.migrator.from2to3.NpcRename;
import org.betonquest.betonquest.config.migrator.from2to3.PackageSeparator;
import org.betonquest.betonquest.config.migrator.from2to3.PickRandomPercentage;
import org.betonquest.betonquest.config.migrator.from2to3.PlaceholderPathQuoting;
import org.betonquest.betonquest.config.migrator.from2to3.RandomNumberQuoting;
import org.betonquest.betonquest.config.migrator.from2to3.RandomNumberReformat;
import org.betonquest.betonquest.config.migrator.from2to3.RemoveLegacyPointModification;
import org.betonquest.betonquest.config.migrator.from2to3.RemoveStringList;
import org.betonquest.betonquest.config.migrator.from2to3.RunActionMigrator;
import org.betonquest.betonquest.config.migrator.from2to3.StateConditionsMigrator;
import org.betonquest.betonquest.config.migrator.from2to3.VariablesRename;
import org.betonquest.betonquest.lib.config.patcher.migration.BetonQuestMigratorVersion;
import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.patcher.migration.VersionMissmatchException;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.betonquest.betonquest.lib.version.VersionComparisonStrategies;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jetbrains.annotations.VisibleForTesting;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Migrates {@link Quest}s by Versions.
 */
public class QuestMigrator {

    /**
     * The path to the quest's version in the package.
     */
    private static final String QUEST_VERSION_PATH = "package.version";

    /**
     * "Version" String indicating that all migrations should be applied.
     */
    private static final String LEGACY = "legacy";

    /**
     * Custom logger for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The legacy migrations.
     */
    private final List<QuestMigration> legacyMigrations;

    /**
     * The migrations by their version.
     */
    private final NavigableMap<BetonQuestMigratorVersion, QuestMigration> migrations;

    /**
     * The newest package version.
     */
    private final BetonQuestMigratorVersion fallbackVersion;

    /**
     * Create a new Quest Migrator with custom migrations.
     *
     * @param log              the custom logger for this class
     * @param legacyMigrations the legacy migrations to apply if no version is set
     * @param migrations       the migrations by their version
     * @param fallbackVersion  the version to set if no migrator is applied
     */
    @VisibleForTesting
    QuestMigrator(final BetonQuestLogger log, final List<QuestMigration> legacyMigrations,
                  final Map<Version, QuestMigration> migrations, final Version fallbackVersion) {
        this.log = log;
        this.legacyMigrations = legacyMigrations;
        this.migrations = new TreeMap<>(Comparator.comparing(BetonQuestMigratorVersion::wrappedVersion));
        for (final Map.Entry<Version, QuestMigration> entry : migrations.entrySet()) {
            this.migrations.put(new BetonQuestMigratorVersion(entry.getKey()), entry.getValue());
        }
        this.fallbackVersion = new BetonQuestMigratorVersion(fallbackVersion);
    }

    /**
     * Create a new Quest Migrator with BQ Migrations.
     *
     * @param log               the custom logger for the class
     * @param pluginDescription the PluginDescriptionFile containing a semantic version,
     *                          used as fallback when no migrator is applied
     */
    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    public QuestMigrator(final BetonQuestLogger log, final PluginDescriptionFile pluginDescription) {
        this.log = log;
        this.legacyMigrations = getLegacy();
        this.migrations = new TreeMap<>(Comparator.comparing(BetonQuestMigratorVersion::wrappedVersion));
        migrations.put(questVersion("3.0.0", 1), new LanguageRename());
        migrations.put(questVersion("3.0.0", 2), new NpcRename());
        migrations.put(questVersion("3.0.0", 3), new AddSimpleTypeToQuestItem());
        migrations.put(questVersion("3.0.0", 4), new ListNamesRenameToPlural());
        migrations.put(questVersion("3.0.0", 5), new PickRandomPercentage());
        migrations.put(questVersion("3.0.0", 6), new MoveMenuItems());
        migrations.put(questVersion("3.0.0", 7), new MoonPhaseRename());
        migrations.put(questVersion("3.0.0", 8), new RemoveStringList());
        migrations.put(questVersion("3.0.0", 9), new VariablesRename());
        migrations.put(questVersion("3.0.0", 10), new HeadOwnerMigrator());
        migrations.put(questVersion("3.0.0", 11), new NpcEventsRename());
        migrations.put(questVersion("3.0.0", 12), new FolderTimeUnit());
        migrations.put(questVersion("3.0.0", 13), new PackageSeparator());
        migrations.put(questVersion("3.0.0", 14), new RemoveLegacyPointModification());
        migrations.put(questVersion("3.0.0", 15), new DynamicHologramTopLine());
        migrations.put(questVersion("3.0.0", 16), new EventsToActionsRename());
        migrations.put(questVersion("3.0.0", 17), new AutoOnceObjective());
        migrations.put(questVersion("3.1.0", 1), new BurnDurationArgumentName());
        migrations.put(questVersion("3.2.0", 1), new DeleteEffectAny());
        migrations.put(questVersion("3.2.0", 2), new ChestGiveDropFlag());
        migrations.put(questVersion("3.4.0", 1), new EffectLibParticleRename());
        migrations.put(questVersion("3.4.0", 2), new StateConditionsMigrator());
        migrations.put(questVersion("3.4.0", 3), new RunActionMigrator());
        migrations.put(questVersion("3.4.0", 4), new CheckConditionMigrator());
        migrations.put(questVersion("3.4.0", 5), new RandomNumberReformat());
        migrations.put(questVersion("3.4.0", 6), new RandomNumberQuoting());
        migrations.put(questVersion("3.4.0", 7), new MathToFunction());
        migrations.put(questVersion("3.4.0", 8), new PlaceholderPathQuoting("constant"));
        migrations.put(questVersion("3.4.0", 9), new PlaceholderPathQuoting("translate"));
        this.fallbackVersion = questVersion(pluginDescription.getVersion(), 0);
    }

    private BetonQuestMigratorVersion questVersion(final String semanticVersion, final int number) {
        final String numericVersionPart = semanticVersion.contains("-") ? semanticVersion.substring(0, semanticVersion.indexOf('-')) : semanticVersion;
        return new BetonQuestMigratorVersion("%s-QUEST-%d".formatted(numericVersionPart, number));
    }

    private List<QuestMigration> getLegacy() {
        return List.of(
                new EventScheduling(),
                new PackageSection(),
                new NpcHolograms(),
                new EffectLib(),
                new MmoUpdates(),
                new RemoveEntity(),
                new RideUpdates(),
                new AuraSkillsRename(),
                new FabledRename()
        );
    }

    /**
     * Updates the Quest to the newest version.
     *
     * @param quest the Quest to update
     * @throws InvalidConfigurationException when an error occurs
     * @throws IOException                   when an error occurs
     * @throws VersionMissmatchException     when the Quest version is newer than the max settable version
     */
    @SuppressWarnings({"PMD.CyclomaticComplexity", "PMD.AvoidCatchingGenericException", "PMD.CognitiveComplexity"})
    public void migrate(final Quest quest) throws IOException, InvalidConfigurationException, VersionMissmatchException {
        log.debug("Attempting to migrate package '%s'.".formatted(quest.getQuestPath()));
        final String versionString = quest.getQuestConfig().getString(QUEST_VERSION_PATH);
        final BetonQuestMigratorVersion lastVersionToSet = migrations.isEmpty() ? fallbackVersion : migrations.lastKey();
        if (versionString == null) {
            log.debug("  No version present, just setting to '%s'.".formatted(lastVersionToSet));
            lastVersionToSet.setVersion(quest, QUEST_VERSION_PATH);
            quest.saveAll();
            return;
        }

        final Map<BetonQuestMigratorVersion, QuestMigration> actualMigrations;
        if (LEGACY.equalsIgnoreCase(versionString)) {
            log.debug("  Legacy identifier set, applying legacy and versioned migrations.");
            for (final QuestMigration legacyMigration : legacyMigrations) {
                try {
                    legacyMigration.migrate(quest);
                } catch (final Exception e) {
                    throw new InvalidConfigurationException("Unexpected error while applying legacy migration: %s".formatted(e.getMessage()), e);
                }
                quest.saveAll();
            }
            actualMigrations = migrations;
        } else {
            final BetonQuestMigratorVersion otherVersion = new BetonQuestMigratorVersion(versionString);
            if (lastVersionToSet.equals(otherVersion)) {
                log.debug("  Version '%s' is up to date.".formatted(otherVersion));
                return;
            }
            if (lastVersionToSet.wrappedVersion().isOlderThan(VersionComparisonStrategies.DEFAULT, otherVersion.wrappedVersion())) {
                throw new VersionMissmatchException(("The version '%s' is newer than the latest known version '%s', "
                        + "quests with newer versions will probably cause issues. If you know that won't be the case "
                        + "you can change the quest version to the latest known").formatted(otherVersion, lastVersionToSet));
            }
            log.debug("  Migrating from version '%s' to '%s'.".formatted(otherVersion, lastVersionToSet));
            actualMigrations = migrations.tailMap(otherVersion, false);
        }

        if (actualMigrations.isEmpty()) {
            log.debug("  No newer migrations found, just setting version to '%s'.".formatted(lastVersionToSet));
            lastVersionToSet.setVersion(quest, QUEST_VERSION_PATH);
            quest.saveAll();
            return;
        }

        for (final Map.Entry<BetonQuestMigratorVersion, QuestMigration> entry : actualMigrations.entrySet()) {
            try {
                entry.getValue().migrate(quest);
            } catch (final Exception e) {
                throw new InvalidConfigurationException("Unexpected error while applying migration '%s': %s".formatted(entry.getKey(), e.getMessage()), e);
            }
            entry.getKey().setVersion(quest, QUEST_VERSION_PATH);
            quest.saveAll();
        }
    }
}
