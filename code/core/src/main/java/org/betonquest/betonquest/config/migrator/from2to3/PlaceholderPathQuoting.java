package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;

/**
 * Migrates the path of a placeholder type to be quoted.
 */
public final class PlaceholderPathQuoting implements QuestMigration {

    /**
     * The placeholder type whose path should be quoted.
     */
    private final String placeholderName;

    /**
     * Creates a migration that quotes the path of the given placeholder type.
     *
     * @param placeholderName the placeholder type whose path should be quoted
     */
    public PlaceholderPathQuoting(final String placeholderName) {
        this.placeholderName = placeholderName;
    }

    @Override
    public void migrate(final Quest quest) {
        replacePlaceholders(quest.getQuestConfig(), placeholderName + ".", this::quotePath);
    }

    private String quotePath(final String placeholder) {
        final String content = placeholder.substring(1, placeholder.length() - 1);
        final int typeStart = getPlaceholderTypeStart(content);
        final int pathStart = typeStart + placeholderName.length() + 1;
        final String path = content.substring(pathStart);
        if (isQuoted(path)) {
            return placeholder;
        }
        return placeholder.substring(0, pathStart + 1) + "{" + path + "}%";
    }

    private boolean isQuoted(final String path) {
        if (path.length() < 2 || path.charAt(0) != '{' || path.charAt(path.length() - 1) != '}') {
            return false;
        }
        return quotingDepth(path) == 0;
    }

    private int quotingDepth(final String path) {
        int depth = 0;
        for (int index = 0; index < path.length(); index++) {
            final char character = path.charAt(index);
            switch (character) {
                case '\\' -> index++;
                case '{' -> depth++;
                case '}' -> {
                    depth--;
                    if (depth == 0 && index < path.length() - 1) {
                        return depth;
                    }
                }
                default -> {
                }
            }
        }
        return depth;
    }
}
