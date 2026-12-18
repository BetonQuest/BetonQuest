package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;

import java.util.ArrayList;
import java.util.List;

/**
 * Migrates placeholder boundaries of the randomnumber placeholder to the quoted placeholder syntax.
 */
public class RandomNumberQuoting implements QuestMigration {

    /**
     * The name prefix of the randomnumber placeholder.
     */
    private static final String PLACEHOLDER_NAME = "randomnumber.";

    /**
     * The number of boundary arguments.
     */
    private static final int BOUNDARY_COUNT = 2;

    /**
     * Creates a new randomnumber quoting migrator.
     */
    public RandomNumberQuoting() {
    }

    @Override
    public void migrate(final Quest quest) {
        replacePlaceholders(quest.getQuestConfig(), PLACEHOLDER_NAME, this::migratePlaceholder);
    }

    private String migratePlaceholder(final String placeholder) {
        final String content = placeholder.substring(1, placeholder.length() - 1);
        final int prefixEnd = getTypeStart(content) + PLACEHOLDER_NAME.length();
        final List<String> arguments = splitArguments(content.substring(prefixEnd));
        for (int index = 0; index < Math.min(BOUNDARY_COUNT, arguments.size()); index++) {
            arguments.set(index, quoteBoundary(arguments.get(index)));
        }
        return placeholder.substring(0, prefixEnd + 1) + String.join(".", arguments) + "%";
    }

    private int getTypeStart(final String content) {
        for (int index = 0; index < content.length(); index++) {
            if (content.charAt(index) == '\\') {
                index++;
            } else if (content.charAt(index) == '>') {
                return index + 1;
            }
        }
        return 0;
    }

    private String quoteBoundary(final String argument) {
        if (argument.length() < 2 || argument.charAt(0) != '{' || argument.charAt(argument.length() - 1) != '}') {
            return argument;
        }
        final String content = argument.substring(1, argument.length() - 1);
        if (content.isEmpty() || content.charAt(0) == '%' || isNumber(content)) {
            return argument;
        }
        return "{%" + content + "%}";
    }

    private List<String> splitArguments(final String arguments) {
        final List<String> result = new ArrayList<>();
        int depth = 0;
        int start = 0;
        int index = 0;
        while (index < arguments.length()) {
            switch (arguments.charAt(index)) {
                case '\\' -> index++;
                case '{' -> depth++;
                case '}' -> depth--;
                case '.' -> {
                    if (depth == 0) {
                        result.add(arguments.substring(start, index));
                        start = index + 1;
                    }
                }
                default -> {
                }
            }
            index++;
        }
        result.add(arguments.substring(start));
        return result;
    }

    private boolean isNumber(final String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (final NumberFormatException e) {
            return false;
        }
    }
}
