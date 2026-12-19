package org.betonquest.betonquest.api.text;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.jetbrains.annotations.Contract;

/**
 * A parser can convert a plain string into formatted components and back.
 *
 * @since 3.0.0
 */
public interface TextParser {

    /**
     * Parse a text into a component.
     *
     * @param text the text to parse
     * @return the parsed component
     * @throws QuestException if the text could not be parsed
     * @since 3.0.0
     */
    @Contract(pure = true, value = "!null -> new")
    Component parse(String text) throws QuestException;

    /**
     * Serialize a component into a plain string.
     *
     * @param component the component to serialize
     * @return the serialized string
     * @throws QuestException if the component could not be serialized
     * @since 3.4.0
     */
    @Contract(pure = true, value = "!null -> new")
    String serialize(Component component) throws QuestException;
}
