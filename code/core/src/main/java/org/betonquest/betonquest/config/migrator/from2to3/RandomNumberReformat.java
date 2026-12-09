package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.api.config.section.multi.MultiConfiguration;
import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Migrates the randomnumber placeholder to its new argument format.
 */
public class RandomNumberReformat implements QuestMigration {

    /**
     * The old whole-number mode name.
     */
    private static final String WHOLE_NUMBER = "whole";

    /**
     * The pattern matching old randomnumber placeholder instructions.
     */
    private static final Pattern OLD_PLACEHOLDER = Pattern.compile(
            "%randomnumber\\.(whole|decimal(?:~(-?\\d+))?)\\.([^~%]+)~([^%]+)%", Pattern.CASE_INSENSITIVE);

    /**
     * Creates a new randomnumber placeholder migrator.
     */
    public RandomNumberReformat() {
    }

    @Override
    public void migrate(final Quest quest) {
        final MultiConfiguration config = quest.getQuestConfig();
        for (final String key : config.getKeys(true)) {
            migrateValue(config, key);
        }
    }

    private void migrateValue(final MultiConfiguration config, final String key) {
        if (config.isConfigurationSection(key)) {
            return;
        }
        if (config.isList(key)) {
            migrateList(config, key);
            return;
        }
        final String value = config.getString(key);
        if (value != null) {
            final String migrated = migratePlaceholder(value);
            if (!migrated.equals(value)) {
                config.set(key, migrated);
            }
        }
    }

    private void migrateList(final MultiConfiguration config, final String key) {
        final List<String> values = config.getStringList(key);
        boolean changed = false;
        for (int index = 0; index < values.size(); index++) {
            final String migrated = migratePlaceholder(values.get(index));
            if (!migrated.equals(values.get(index))) {
                values.set(index, migrated);
                changed = true;
            }
        }
        if (changed) {
            config.set(key, values);
        }
    }

    private String migratePlaceholder(final String value) {
        final Matcher matcher = OLD_PLACEHOLDER.matcher(value);
        final StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            final String type = matcher.group(1);
            final String min = escapeDecimalArgument(matcher.group(3));
            final String max = escapeDecimalArgument(matcher.group(4));
            final String decimalFlag = getDecimalFlag(type, matcher.group(2));
            final String replacement = "%randomnumber." + min + "." + max + decimalFlag + "%";
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private String getDecimalFlag(final String type, @Nullable final String precision) {
        if (WHOLE_NUMBER.equalsIgnoreCase(type)) {
            return "";
        }
        if (precision == null) {
            return ".decimal";
        }
        final int places = Integer.parseInt(precision);
        return places > 0 ? ".decimal:%d".formatted(places) : ".decimal";
    }

    private String escapeDecimalArgument(final String argument) {
        if (!argument.contains(".") || argument.startsWith("{") && argument.endsWith("}")) {
            return argument;
        }
        try {
            Double.parseDouble(argument);
            return "{%s}".formatted(argument);
        } catch (final NumberFormatException e) {
            return argument;
        }
    }
}
