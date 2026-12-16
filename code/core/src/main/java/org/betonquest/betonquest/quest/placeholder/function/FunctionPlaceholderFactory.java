package org.betonquest.betonquest.quest.placeholder.function;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.FunctionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.placeholder.NullablePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholderFactory;
import org.betonquest.betonquest.api.service.function.Functions;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for creating {@link FunctionPlaceholder} instances from {@link Instruction}s.
 */
public class FunctionPlaceholderFactory implements PlayerlessPlaceholderFactory, PlayerPlaceholderFactory {

    /**
     * The {@link Functions} service used to retrieve and evaluate functions.
     */
    private final Functions functions;

    /**
     * Creates a new function placeholder factory.
     *
     * @param functions the {@link Functions} service used to retrieve and evaluate functions
     */
    public FunctionPlaceholderFactory(final Functions functions) {
        this.functions = functions;
    }

    @Override
    public PlayerlessPlaceholder parsePlayerless(final Instruction instruction) throws QuestException {
        return parseInstruction(instruction);
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        return parseInstruction(instruction);
    }

    private NullablePlaceholderAdapter parseInstruction(final Instruction instruction) throws QuestException {
        final Argument<FunctionIdentifier> functionIdentifier = instruction.identifier(FunctionIdentifier.class).get();
        final List<Argument<String>> assignments = new ArrayList<>();
        while (instruction.hasNext()) {
            assignments.add(instruction.string().get());
        }
        return new NullablePlaceholderAdapter(new FunctionPlaceholder(functions, functionIdentifier, assignments));
    }
}
