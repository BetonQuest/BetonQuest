package org.betonquest.betonquest.text.parser;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.bukkit.ChatColor;

import java.util.function.Function;

/**
 * A parser that uses legacy formatting codes to parse text.
 */
public class LegacyParser implements TextParser {

    /**
     * The legacy component serializer to use for parsing text.
     */
    private final LegacyComponentSerializer serializer;

    /**
     * Modification function to apply to the text before parsing.
     */
    private final Function<String, String> modification;

    /**
     * Constructs a new legacy parser for parsing text.
     * <p>
     * This implementation calls {@link ChatColor#translateAlternateColorCodes(char, String)} with the `&amp;` character.
     * So you need to pass a serializer that supports the
     * {@link LegacyComponentSerializer#SECTION_CHAR} character to support the `&amp;` and `§` characters.
     *
     * @param modification modification function to apply to the text before parsing
     * @param serializer   the legacy component serializer to use for parsing texts
     */
    public LegacyParser(final LegacyComponentSerializer serializer, final Function<String, String> modification) {
        this.serializer = serializer;
        this.modification = modification;
    }

    /**
     * Constructs a new legacy parser for parsing text.
     * <p>
     * This implementation calls {@link ChatColor#translateAlternateColorCodes(char, String)} with the `&amp;` character.
     * So you need to pass a serializer that supports the
     * {@link LegacyComponentSerializer#SECTION_CHAR} character to support the `&amp;` and `§` characters.
     *
     * @param serializer the legacy component serializer to use for parsing texts
     */
    public LegacyParser(final LegacyComponentSerializer serializer) {
        this(serializer, Function.identity());
    }

    /**
     * Constructs a new legacy parser for parsing text.
     * <p>
     * This implementation uses the {@link LegacyComponentSerializer#legacySection()} serializer.
     */
    public LegacyParser() {
        this(LegacyComponentSerializer.legacySection());
    }

    @Override
    public Component parse(final String text) {
        final String input = modification.apply(text);
        final String textToTranslate = input.replaceAll("(?<!\\\\)\\\\n", "\n");
        return serializer.deserialize(ChatColor.translateAlternateColorCodes('&', textToTranslate));
    }

    @Override
    public String serialize(final Component component) throws QuestException {
        return serializer.serialize(component);
    }
}
