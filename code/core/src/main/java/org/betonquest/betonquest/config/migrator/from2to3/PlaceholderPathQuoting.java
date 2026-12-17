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
        replacePlaceholders(quest.getQuestConfig(), "", this::quotePath);
    }

    private String quotePath(final String placeholder) {
        final String content = placeholder.substring(1, placeholder.length() - 1);
        final int typeStart = getTypeStart(content);
        final String typePrefix = placeholderName + ".";
        if (!content.startsWith(typePrefix, typeStart)) {
            return placeholder;
        }
        final int pathStart = typeStart + typePrefix.length();
        final String path = content.substring(pathStart);
        if (isQuoted(path)) {
            return placeholder;
        }
        return placeholder.substring(0, pathStart + 1) + "{" + path + "}%";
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

    private boolean isQuoted(final String path) {
        if (path.length() < 2 || path.charAt(0) != '{' || path.charAt(path.length() - 1) != '}') {
            return false;
        }
        int depth = 0;
        for (int index = 0; index < path.length(); index++) {
            final char character = path.charAt(index);
            if (character == '\\') {
                index++;
            } else if (character == '{') {
                depth++;
            } else if (character == '}') {
                depth--;
                if (depth == 0 && index < path.length() - 1) {
                    return false;
                }
            }
        }
        return depth == 0;
    }
}
