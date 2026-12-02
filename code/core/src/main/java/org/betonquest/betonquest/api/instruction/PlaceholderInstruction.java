package org.betonquest.betonquest.api.instruction;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.argument.ArgumentParsers;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.lib.instruction.tokenizer.Token;
import org.betonquest.betonquest.lib.instruction.tokenizer.Tokenizer;

import java.util.stream.Stream;

/**
 * The {@link PlaceholderInstruction}. Primary object for placeholder input parsing.
 */
public class PlaceholderInstruction extends DefaultInstruction {

    /**
     * Regular expression that can be used to split placeholders correctly.
     */
    private static final Tokenizer DOT_TOKENIZER = (instruction) -> Stream.of(instruction.split("\\."))
            .map(elem -> new Token(null, elem)).toArray(Token[]::new);

    /**
     * Constructs a new {@link PlaceholderInstruction} with the given quest package, placeholder identifier, and instruction.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param packageManager     the quest package manager to get quest packages from
     * @param pack               the quest package that this instruction belongs to.
     * @param identifier         the identifier of the placeholder.
     * @param parsers            the parsers to use for parsing the instruction's arguments.
     * @param instruction        the instruction string. It should start and end with '%' character.
     * @throws QuestException if the instruction could not be tokenized,
     *                        or if the instruction does not start and end with '%' character.
     */
    public PlaceholderInstruction(final PlaceholderManager placeholderManager, final QuestPackageManager packageManager, final QuestPackage pack,
                                  final Identifier identifier, final ArgumentParsers parsers, final String instruction) throws QuestException {
        super(placeholderManager, packageManager, DOT_TOKENIZER, pack, identifier, parsers, cleanInstruction(instruction));
    }

    /**
     * Constructs a new PlaceholderInstruction with the given quest package, placeholder identifier, and instruction.
     *
     * @param instruction The raw instruction string for this placeholder.
     * @param identifier  The identifier for this placeholder.
     */
    public PlaceholderInstruction(final PlaceholderInstruction instruction, final Identifier identifier) {
        super(instruction, identifier);
    }

    private static String cleanInstruction(final String instruction) throws QuestException {
        if (!instruction.isEmpty() && instruction.charAt(0) != '%' && !instruction.endsWith("%")) {
            throw new QuestException("Placeholder instruction does not start and end with '%' character");
        }
        return instruction.substring(1, instruction.length() - 1);
    }

    @Override
    public PlaceholderInstruction copy() {
        return copy(getID());
    }

    @Override
    public PlaceholderInstruction copy(final Identifier newID) {
        return new PlaceholderInstruction(this, newID);
    }
}
