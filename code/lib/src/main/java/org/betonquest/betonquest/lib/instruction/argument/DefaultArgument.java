package org.betonquest.betonquest.lib.instruction.argument;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.ValueParser;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.lib.instruction.tokenizer.Token;
import org.betonquest.betonquest.lib.instruction.tokenizer.TokenizerException;
import org.betonquest.betonquest.lib.instruction.tokenizer.placeholder.PlaceholderExtractor;
import org.betonquest.betonquest.lib.instruction.tokenizer.placeholder.PlaceholderExtractorSettings;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represent an argument that can be resolved to the given type.
 *
 * @param <T> the type of the argument
 */
public class DefaultArgument<T> implements Argument<T> {

    /**
     * Supplier of the argument value.
     */
    private final Argument<T> value;

    /**
     * Creates a constant argument.
     *
     * @param value the value of the argument
     */
    public DefaultArgument(final T value) {
        this.value = profile -> value;
    }

    /**
     * Resolves a string that may contain placeholders to an {@link Argument} of the given type.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the package of the instruction in which the argument is used
     * @param input              the string that may contain placeholders
     * @param valueParser        the valueParser to convert the resolved argument to the given type
     * @param earlyValidation    whether to validate the input early to discover bugs and mistakes on creation
     * @param cache              whether to store the result of the first successful apply and use that same object
     *                           for each {@link #getValue(Profile)} - should only be used for unmodifiable objects
     * @throws QuestException if the placeholders could not be created or resolved to the given type
     */
    public DefaultArgument(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack, final String input,
                           final ValueParser<T> valueParser, final boolean earlyValidation, final boolean cache) throws QuestException {
        final List<String> placeholders = findPlaceholders(input);
        if (!placeholders.isEmpty()) {
            final Token[] tokens = getDefaultTokens(input);
            final Map<String, Argument<String>> foundPlaceholders = getPlaceholders(placeholderManager, pack, placeholders);
            value = profile -> valueParser.apply(replaceEscapedPercent(getString(tokens, foundPlaceholders, profile)));
            return;
        }
        final String escapedInput = replaceEscapedPercent(input);
        if (earlyValidation) {
            final T applied = valueParser.apply(escapedInput);
            if (cache) {
                value = profile -> applied;
                return;
            }
        }
        if (cache) {
            value = new CachingArgument<>(valueParser, escapedInput);
        } else {
            value = profile -> valueParser.apply(escapedInput);
        }
    }

    /**
     * Resolves a string that may contain placeholders to an {@link Argument} of the given type.
     * Forwards to {@link #DefaultArgument(PlaceholderManager, QuestPackage, String, ValueParser, boolean, boolean)}
     * with cache to false.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the package of the instruction in which the argument is used
     * @param input              the string that may contain placeholders
     * @param valueParser        the valueParser to convert the resolved argument to the given type
     * @param earlyValidation    whether to validate the input early to discover bugs and mistakes on creation
     * @throws QuestException if the placeholders could not be created or resolved to the given type
     * @deprecated for removal in {@code 4.0.0}
     */
    @Deprecated(forRemoval = true, since = "3.3.0")
    public DefaultArgument(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack, final String input,
                           final ValueParser<T> valueParser, final boolean earlyValidation) throws QuestException {
        this(placeholderManager, pack, input, valueParser, earlyValidation, false);
    }

    /**
     * Resolves a string that may contain placeholders to an {@link Argument} of the given type.
     * Forwards to {@link #DefaultArgument(PlaceholderManager, QuestPackage, String, ValueParser, boolean, boolean)}
     * with earlyValidation set to true by default and cache to false.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the package of the instruction in which the argument is used
     * @param input              the string that may contain placeholders
     * @param valueParser        the valueParser to convert the resolved argument to the given type
     * @throws QuestException if the placeholders could not be created or resolved to the given type
     */
    public DefaultArgument(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack, final String input,
                           final ValueParser<T> valueParser) throws QuestException {
        this(placeholderManager, pack, input, valueParser, true, false);
    }

    private List<String> findPlaceholders(final String input) {
        final List<String> placeholders = new ArrayList<>();
        final Token[] tokens;
        try {
            tokens = new PlaceholderExtractor(PlaceholderExtractorSettings.ONLY_PLACEHOLDERS).tokens(input);
        } catch (final TokenizerException ignored) {
            return placeholders;
        }
        for (final Token token : tokens) {
            final String placeholder = token.value();
            if (placeholder != null) {
                placeholders.add(placeholder);
            }
        }
        return placeholders;
    }

    private Token[] getDefaultTokens(final String input) throws QuestException {
        try {
            return new PlaceholderExtractor(PlaceholderExtractorSettings.DEFAULT).tokens(input);
        } catch (final TokenizerException exception) {
            throw new QuestException("Could not tokenize argument '%s': %s".formatted(input, exception.getMessage()), exception);
        }
    }

    private Map<String, Argument<String>> getPlaceholders(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack,
                                                          final List<String> placeholders) throws QuestException {
        final Map<String, Argument<String>> foundPlaceholders = new HashMap<>();
        for (final String placeholder : placeholders) {
            if (foundPlaceholders.containsKey(placeholder)) {
                continue;
            }
            try {
                final Argument<String> placeholderArgument = placeholderManager.create(pack, replaceEscapedPercent(placeholder));
                foundPlaceholders.put(placeholder, placeholderArgument);
            } catch (final QuestException exception) {
                throw new QuestException("Could not create placeholder '%s': %s".formatted(placeholder, exception.getMessage()), exception);
            }
        }
        return foundPlaceholders;
    }

    private String getString(final Token[] tokens, final Map<String, Argument<String>> foundPlaceholders,
                             @Nullable final Profile profile) throws QuestException {
        final StringBuilder resolvedString = new StringBuilder();
        for (final Token token : tokens) {
            final String tokenValue = token.value();
            if (tokenValue == null) {
                continue;
            }
            final Argument<String> resolved = foundPlaceholders.get(tokenValue);
            if (resolved == null) {
                resolvedString.append(tokenValue);
            } else {
                resolvedString.append(resolved.getValue(profile));
            }
        }
        return resolvedString.toString();
    }

    private String replaceEscapedPercent(final String input) {
        return input.replaceAll("(?<!\\\\)\\\\%", "%");
    }

    @Override
    public T getValue(@Nullable final Profile profile) throws QuestException {
        return value.getValue(profile);
    }

    /**
     * Argument that stores the first successful computed value and releases the input values after that.
     *
     * @param <T> the type of the argument
     */
    private static final class CachingArgument<T> implements Argument<T> {

        /**
         * Value parser to convert the resolved argument to the given type.
         */
        @Nullable
        private ValueParser<T> valueParser;

        /**
         * Input string with all placeholders resolved.
         */
        @Nullable
        private String resolved;

        /**
         * Cached first successful computed value.
         */
        @Nullable
        private T value;

        private CachingArgument(final ValueParser<T> valueParser, final String resolved) {
            this.valueParser = valueParser;
            this.resolved = resolved;
        }

        @Override
        public T getValue(@Nullable final Profile profile) throws QuestException {
            if (value == null) {
                value = Objects.requireNonNull(valueParser).apply(resolved);
                valueParser = null;
                resolved = null;
            }
            return value;
        }
    }
}
