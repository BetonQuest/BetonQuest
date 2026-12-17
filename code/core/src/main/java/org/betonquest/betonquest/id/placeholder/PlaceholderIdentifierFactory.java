package org.betonquest.betonquest.id.placeholder;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.identifier.factory.DefaultIdentifierFactory;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * A {@link DefaultIdentifierFactory} for {@link PlaceholderIdentifier}s.
 */
public class PlaceholderIdentifierFactory extends DefaultIdentifierFactory<PlaceholderIdentifier> {

    /**
     * The space character.
     */
    public static final char SPACE_CHAR = ' ';

    /**
     * The escape character.
     */
    public static final char ESCAPE_CHAR = '\\';

    /**
     * The character opening a quote.
     */
    public static final char OPEN_QUOTE_CHAR = '{';

    /**
     * The character closing a quote.
     */
    public static final char END_QUOTE_CHAR = '}';

    /**
     * Create a new identifier factory.
     *
     * @param packageManager the quest package manager to resolve relative paths
     */
    public PlaceholderIdentifierFactory(final QuestPackageManager packageManager) {
        super(packageManager, "Placeholder");
    }

    @Override
    @SuppressWarnings("PMD.CognitiveComplexity")
    protected boolean containsInvalidSpaces(final String input) {
        int quoteDepth = 0;
        boolean escaped = false;
        boolean hasUnbalancedQuote = false;
        boolean hasSpaceInQuote = false;
        for (int i = 0; i < input.length(); i++) {
            final char character = input.charAt(i);
            if (character == SPACE_CHAR) {
                if (quoteDepth == 0) {
                    return true;
                }
                hasSpaceInQuote = true;
            }
            if (escaped) {
                escaped = false;
            } else if (character == ESCAPE_CHAR) {
                escaped = true;
            } else if (character == OPEN_QUOTE_CHAR) {
                quoteDepth++;
            } else if (character == END_QUOTE_CHAR) {
                if (quoteDepth == 0) {
                    hasUnbalancedQuote = true;
                } else {
                    quoteDepth--;
                }
            }
        }
        return hasSpaceInQuote && (quoteDepth != 0 || hasUnbalancedQuote);
    }

    @SuppressWarnings("PMD.CyclomaticComplexity")
    private String escapeSeparatorsInQuotes(final String input) {
        final StringBuilder result = new StringBuilder(input.length());
        int quoteDepth = 0;
        boolean escaped = false;
        for (int i = 0; i < input.length(); i++) {
            final char character = input.charAt(i);
            if (character == '>' && quoteDepth > 0 && !escaped) {
                result.append(ESCAPE_CHAR);
            }
            result.append(character);
            if (escaped) {
                escaped = false;
            } else if (character == ESCAPE_CHAR) {
                escaped = true;
            } else if (character == OPEN_QUOTE_CHAR) {
                quoteDepth++;
            } else if (character == END_QUOTE_CHAR && quoteDepth > 0) {
                quoteDepth--;
            }
        }
        return result.toString();
    }

    @Override
    public PlaceholderIdentifier parseIdentifier(@Nullable final QuestPackage source, final String identifier) throws QuestException {
        final String instruction = escapeSeparatorsInQuotes(identifier.substring(1, identifier.length() - 1));
        final Map.Entry<QuestPackage, String> entry = parse(source, instruction);
        return new DefaultPlaceholderIdentifier(entry.getKey(), entry.getValue(), "%" + entry.getValue() + "%");
    }
}
