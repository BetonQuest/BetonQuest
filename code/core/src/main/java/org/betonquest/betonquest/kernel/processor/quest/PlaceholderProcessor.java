package org.betonquest.betonquest.kernel.processor.quest;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.TypeFactory;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.kernel.processor.TypedQuestProcessor;
import org.betonquest.betonquest.kernel.processor.adapter.PlaceholderAdapter;
import org.betonquest.betonquest.kernel.registry.quest.PlaceholderTypeRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * Stores Placeholders and resolve them.
 */
public class PlaceholderProcessor extends TypedQuestProcessor<PlaceholderIdentifier, PlaceholderAdapter> implements PlaceholderManager {

    /**
     * Empty placeholders to satisfy the object structure.
     */
    public static final PlaceholderManager EMPTY_PLACEHOLDER = new PlaceholderManager() {
        @Override
        public PlaceholderAdapter create(@Nullable final QuestPackage pack, final String instruction) throws QuestException {
            throw new QuestException("Not valid");
        }

        @Override
        public String getValue(final QuestPackage pack, final String name, @Nullable final Profile profile) throws QuestException {
            throw new QuestException("Not valid");
        }

        @Override
        public String getValue(final String placeholder, @Nullable final Profile profile) throws QuestException {
            throw new QuestException("Not valid");
        }
    };

    /**
     * The quest package manager to get quest packages from.
     */
    private final QuestPackageManager packManager;

    /**
     * The scheduler provider to run sync tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new {@link PlaceholderManager} to store placeholders, resolves them and create new.
     *
     * @param log                          the custom logger for this class
     * @param packageManager               the quest package manager to get quest packages from
     * @param placeholderTypeRegistry      the available placeholder types
     * @param schedulerProvider            the scheduler provider to run sync tasks
     * @param placeholderIdentifierFactory the factory to create placeholder identifiers
     * @param instructionApi               the instruction api
     */
    public PlaceholderProcessor(final BetonQuestLogger log, final QuestPackageManager packageManager,
                                final PlaceholderTypeRegistry placeholderTypeRegistry,
                                final SchedulerProvider schedulerProvider,
                                final IdentifierFactory<PlaceholderIdentifier> placeholderIdentifierFactory,
                                final Instructions instructionApi) {
        super(log, placeholderTypeRegistry, placeholderIdentifierFactory,
                instructionApi, "Placeholder", "placeholders");
        this.packManager = packageManager;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public void load(final QuestPackage pack) {
        // Empty
    }

    @Override
    public PlaceholderAdapter create(@Nullable final QuestPackage pack, final String instruction)
            throws QuestException {
        final PlaceholderIdentifier placeholderID;
        try {
            placeholderID = getIdentifier(pack, instruction);
        } catch (final QuestException e) {
            throw new QuestException("Could not load placeholder: %s".formatted(e.getMessage()), e);
        }
        final PlaceholderAdapter existingPlaceholder = values.get(placeholderID);
        if (existingPlaceholder != null) {
            return existingPlaceholder;
        }
        final Instruction instructionVar = instructionApi.createPlaceholder(placeholderID, placeholderID.readRawInstruction());
        final TypeFactory<PlaceholderAdapter> placeholderFactory = types.getFactory(instructionVar.current());
        final PlaceholderAdapter placeholder = placeholderFactory.parseInstruction(instructionVar);
        values.put(placeholderID, placeholder);
        log.debug(placeholder.getPackage(), "Placeholder '%s' loaded.".formatted(placeholderID));
        return placeholder;
    }

    @Override
    public String getValue(final QuestPackage pack, final String name, @Nullable final Profile profile) throws QuestException {
        final PlaceholderAdapter placeholder;
        try {
            placeholder = create(pack, name);
        } catch (final QuestException e) {
            throw new QuestException("Could not create placeholder '%s': %s".formatted(name, e.getMessage()), e);
        }
        final Player player = getPlayer(profile);
        if (placeholder.isPrimaryThreadEnforced() && !isCorrectThread(player)) {
            return valueSync(profile, name, placeholder, player);
        }
        return value(profile, name, placeholder);
    }

    @Override
    public String getValue(final String placeholder, @Nullable final Profile profile) throws QuestException {
        final int index = placeholder.indexOf(':');
        if (index == -1) {
            throw new QuestException("Placeholder without explicit package '%s', expected format '<package>:<placeholder>'".formatted(placeholder));
        }
        final String packString = placeholder.substring(0, index);
        final QuestPackage pack = packManager.getPackage(packString);
        if (pack == null) {
            throw new QuestException("The placeholder '%s' references the non-existent package '%s'".formatted(placeholder, packString));
        }
        final String value = placeholder.substring(index + 1);
        return getValue(pack, '%' + value + '%', profile);
    }

    private String valueSync(@Nullable final Profile profile, final String placeholderString, final PlaceholderAdapter placeholder,
                             @Nullable final Player player) throws QuestException {
        try {
            final Callable<String> callable = () -> value(profile, placeholderString, placeholder);
            return (player == null ? schedulerProvider.callSync(callable)
                    : schedulerProvider.callSyncForEntity(player, callable)).get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(placeholder.getPackage(), e);
            throw new QuestException(e);
        }
    }

    private String value(@Nullable final Profile profile, final String placeholderString, final PlaceholderAdapter placeholder) throws QuestException {
        try {
            return placeholder.getValue(profile);
        } catch (final QuestException e) {
            throw new QuestException("Error while resolving '%s' placeholder: %s".formatted(placeholderString, e.getMessage()), e);
        }
    }

    @Nullable
    private static Player getPlayer(@Nullable final Profile profile) {
        return profile == null ? null : profile.getOnlineProfile().map(OnlineProfile::getPlayer).orElse(null);
    }

    private boolean isCorrectThread(@Nullable final Player player) {
        return player == null ? schedulerProvider.isPrimaryThread() : schedulerProvider.isOwnedByCurrentRegion(player);
    }
}
