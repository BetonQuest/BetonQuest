package org.betonquest.betonquest.text;

import org.betonquest.betonquest.api.LanguageProvider;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.argument.parser.StringParser;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.data.PlayerDataStorage;
import org.betonquest.betonquest.lib.instruction.argument.DefaultArgument;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Text loaded from a Configuration Section identified by languages.
 */
public class ParsedSectionText extends ParsedText {

    /**
     * Loads value(s) from a key in a section, potentially identified by a language key.
     * When there is no section, the value will be identified by the default language.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param textParser         the text parser to parse the text
     * @param playerDataStorage  the player data storage to get the player's language
     * @param pack               the pack to resolve placeholders
     * @param section            the section to load from
     * @param path               where the value(s) are stored in the section
     * @param languageProvider   the language provider to get the default language
     * @throws QuestException if there is no value, the default language is missing or the section format is invalid
     */
    public ParsedSectionText(final PlaceholderManager placeholderManager, final TextParser textParser,
                             final PlayerDataStorage playerDataStorage, @Nullable final QuestPackage pack,
                             final ConfigurationSection section, @Nullable final String path,
                             final LanguageProvider languageProvider) throws QuestException {
        super(textParser, parse(placeholderManager, pack, section, path, languageProvider), playerDataStorage, languageProvider);
    }

    private static Map<String, Argument<String>> parse(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack,
                                                       final ConfigurationSection section, @Nullable final String path,
                                                       final LanguageProvider languageProvider) throws QuestException {
        final StringParser stringParser = new StringParser();
        if (path == null || section.isConfigurationSection(path)) {
            return parseSection(placeholderManager, pack, section, path, stringParser);
        }
        if (section.isList(path)) {
            return Map.of(languageProvider.getDefaultLanguage(), new DefaultArgument<>(placeholderManager, pack,
                    String.join("\n", section.getStringList(path)), stringParser, true, true));
        }
        if (section.isString(path)) {
            final String raw = section.getString(path);
            if (raw == null) {
                throw new QuestException("No string value for '%s'".formatted(path));
            }
            return Map.of(languageProvider.getDefaultLanguage(), new DefaultArgument<>(placeholderManager, pack, raw, stringParser, true, true));
        }
        throw new QuestException("The '%s' is missing".formatted(path));
    }

    @SuppressWarnings("PMD.CyclomaticComplexity")
    private static Map<String, Argument<String>> parseSection(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack,
                                                              final ConfigurationSection textSection, @Nullable final String path,
                                                              final StringParser stringParser) throws QuestException {
        final ConfigurationSection subSection = path == null ? textSection : textSection.getConfigurationSection(path);
        if (subSection == null) {
            throw new QuestException("No configuration section for '%s'".formatted(path));
        }
        final Map<String, Argument<String>> texts = new HashMap<>();
        for (final String key : subSection.getKeys(false)) {
            if (subSection.isList(key)) {
                texts.put(key, new DefaultArgument<>(placeholderManager, pack,
                        String.join("\n", subSection.getStringList(key)), stringParser, true, true));
                continue;
            }
            final String raw = subSection.getString(key);
            if (raw == null) {
                throw new QuestException("No string value for key '%s'".formatted(key));
            }
            texts.put(key, new DefaultArgument<>(placeholderManager, pack, raw, stringParser, true, true));
        }
        if (texts.isEmpty()) {
            throw new QuestException("No values defined");
        }
        return texts;
    }
}
