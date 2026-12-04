package org.betonquest.betonquest.lib.instruction.argument;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.ValueParser;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Represent an argument that can be resolved to the given type.
 *
 * @param <T> the type of the argument
 */
public class DefaultArgument<T> implements Argument<T> {

    /**
     * The pattern to match placeholders in a string marked with percent signs.<br>
     * The percentage can be escaped with a backslash, and the backslash can be escaped with another backslash.
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("(?<!\\\\)(?:\\\\\\\\)*(%((?:[^%\\\\]|\\\\.)*?)%)(?<!\\\\)(?:\\\\\\\\)*");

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
        final Map<String, Argument<String>> foundPlaceholders = getPlaceholders(placeholderManager, pack, input);
        if (!foundPlaceholders.isEmpty()) {
            value = profile -> valueParser.apply(replaceEscapedPercent(getString(input, foundPlaceholders, profile)));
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

    private Map<String, Argument<String>> getPlaceholders(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack,
                                                          final String input)
            throws QuestException {
        final Map<String, Argument<String>> foundPlaceholders = new HashMap<>();
        for (final String placeholder : resolvePlaceholders(input)) {
            try {
                final Argument<String> placeholderArgument = placeholderManager.create(pack, replaceEscapedPercent(placeholder));
                foundPlaceholders.put(placeholder, placeholderArgument);
            } catch (final QuestException exception) {
                throw new QuestException("Could not create placeholder '%s': %s".formatted(placeholder, exception.getMessage()), exception);
            }
        }
        return foundPlaceholders;
    }

    private Set<String> resolvePlaceholders(final String input) {
        return PLACEHOLDER_PATTERN.matcher(input).results()
                .map(MatchResult::group)
                .collect(Collectors.toSet());
    }

    private String getString(final String input, final Map<String, Argument<String>> foundPlaceholders,
                             @Nullable final Profile profile) throws QuestException {
        final Matcher matcher = PLACEHOLDER_PATTERN.matcher(input);
        final StringBuilder resolvedString = new StringBuilder();
        while (matcher.find()) {
            final String placeholder = matcher.group();
            final Argument<String> resolved = foundPlaceholders.get(placeholder);
            if (resolved == null) {
                throw new QuestException("Could not resolve placeholder '%s'".formatted(placeholder));
            }
            matcher.appendReplacement(resolvedString, Matcher.quoteReplacement(resolved.getValue(profile)));
        }
        matcher.appendTail(resolvedString);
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
