package org.betonquest.betonquest.kernel.processor;

import dev.faststats.data.Metric;
import dev.faststats.data.SourceId;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.faststats.FastStatsMetricsProvider;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Does the logic around {@link T}.
 *
 * @param <I> the {@link Identifier} identifying {@link T}
 * @param <T> the quest type being processed
 */
public abstract class QuestProcessor<I extends Identifier, T> implements FastStatsMetricsProvider {

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    protected final BetonQuestLogger log;

    /**
     * The identifier factory to create {@link Identifier}s for this type.
     */
    protected final IdentifierFactory<I> identifierFactory;

    /**
     * Loaded {@link T} identified by their {@link Identifier}.
     */
    protected final Map<I, T> values;

    /**
     * Type name used for logging.
     */
    protected final String readable;

    /**
     * Section name.
     */
    @SourceId
    protected final String internal;

    /**
     * Cached value count for metrics.
     */
    private int cachedValueCount;

    /**
     * Create a new QuestProcessor to store and execute {@link T} logic.
     *
     * @param log               the custom logger for this class
     * @param identifierFactory the identifier factory to create {@link Identifier}s for this type
     * @param readable          the type name used for logging, with the first letter in upper case
     * @param internal          the section name and/or bstats topic identifier
     */
    public QuestProcessor(final BetonQuestLogger log,
                          final IdentifierFactory<I> identifierFactory, final String readable, @SourceId final String internal) {
        this.log = log;
        this.identifierFactory = identifierFactory;
        this.values = new HashMap<>() {
            @Override
            public T put(final I key, final T value) {
                if (key == null) {
                    log.error("Key of %s with value '%s' may not be null.".formatted(readable, value));
                    return null;
                }
                if (value == null) {
                    log.error(key.getPackage(), "Value of %s with key '%s' may not be null.".formatted(readable, key));
                    return null;
                }
                return super.put(key, value);
            }
        };
        this.readable = readable;
        this.internal = internal;
        this.cachedValueCount = 0;
    }

    @Override
    public Set<Metric<?>> getMetrics() {
        return Set.of(Metric.number(internal + "_count", () -> cachedValueCount));
    }

    @Override
    public void reloadMetrics() {
        this.cachedValueCount = values.size();
    }

    /**
     * Clears the values. Used before reloading all QuestPackages.
     */
    public void clear() {
        values.clear();
    }

    /**
     * Gets the number of loaded {@link T}.
     *
     * @return the loaded amount
     */
    public int size() {
        return values.size();
    }

    /**
     * Gets a stored {@link T}.
     *
     * @param identifier the id
     * @return the loaded {@link T}
     * @throws QuestException if nothing is stored for the ID
     */
    public T get(final I identifier) throws QuestException {
        final T object = values.get(identifier);
        if (object == null) {
            throw new QuestException("No %s loaded for ID '%s', check for errors on /bq reload".formatted(readable, identifier));
        }
        return object;
    }

    /**
     * Load all {@link T} from the QuestPackage.
     * <p>
     * Any errors will be logged.
     *
     * @param pack to load the {@link T} from
     */
    public abstract void load(QuestPackage pack);

    /**
     * Creates a new type ID to store the created {@link T} with it.
     *
     * @param pack       the package the ID is in
     * @param identifier the id instruction string
     * @return the new typed ID
     * @throws QuestException if the instruction of the identifier could not be created or
     *                        if the ID could not be parsed
     */
    protected I getIdentifier(@Nullable final QuestPackage pack, final String identifier) throws QuestException {
        return identifierFactory.parseIdentifier(pack, identifier);
    }

    /**
     * Gets the amount of current loaded {@link T} with their readable name.
     *
     * @return the value size with the identifier
     */
    public String readableSize() {
        return size() + " " + getReadableName();
    }

    private boolean sizeOfOnlyOne() {
        return size() == 1;
    }

    /**
     * Gets the readable name of this type.
     *
     * @return the readable name
     */
    public String getReadableName() {
        if (sizeOfOnlyOne()) {
            return readable;
        }
        return switch (readable.toLowerCase(Locale.ROOT).charAt(readable.length() - 1)) {
            case 's', 'x', 'z' -> readable + "es";
            case 'y' -> readable.substring(0, readable.length() - 1) + "ies";
            default -> readable + "s";
        };
    }
}
