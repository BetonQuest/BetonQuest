package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.quest.action.PlayerActionFactory;
import org.betonquest.betonquest.api.quest.action.PlayerlessAction;
import org.betonquest.betonquest.api.quest.action.PlayerlessActionFactory;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;

/**
 * Creates {@link PlaceholderTestAction}s from instructions.
 */
public class PlaceholderTestActionFactory implements PlayerActionFactory, PlayerlessActionFactory {

    /**
     * The value of the independent flag if it set but no explicit value is defined.
     */
    public static final boolean DEFAULT_FLAGGED_TEST_INDEPENDENTLY = true;

    /**
     * The default failure message.
     */
    private static final String DEFAULT_MESSAGE_ON_FAILURE = "Test ''{0}'' on placeholder ''{1}'' failed. Expected ''{2}'', but was ''{3}''.";

    /**
     * The default success message.
     */
    private static final String DEFAULT_MESSAGE_ON_SUCCESS = "Test ''{0}'' on placeholder ''{1}'' succeeded.";

    /**
     * The factory used to create a logger for tests.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The manager used to resolve placeholders.
     */
    private final PlaceholderManager placeholderManager;

    /**
     * Creates the factory.
     *
     * @param loggerFactory      the factory used to create a logger for tests
     * @param placeholderManager the manager used to resolve placeholders
     */
    public PlaceholderTestActionFactory(final BetonQuestLoggerFactory loggerFactory, final PlaceholderManager placeholderManager) {
        this.loggerFactory = loggerFactory;
        this.placeholderManager = placeholderManager;
    }

    @Override
    public PlayerAction parsePlayer(final Instruction instruction) throws QuestException {
        return parse(instruction);
    }

    @Override
    public PlayerlessAction parsePlayerless(final Instruction instruction) throws QuestException {
        return parse(instruction);
    }

    private NullableActionAdapter parse(final Instruction instruction) throws QuestException {
        final Argument<PlaceholderIdentifier> placeholderToTest = instruction.identifier(PlaceholderIdentifier.class).get();
        final Argument<String> expectedValue = instruction.string().get();
        final FlagArgument<Boolean> testIndependently = instruction.bool().getFlag("independent", DEFAULT_FLAGGED_TEST_INDEPENDENTLY);
        final Argument<String> messageOnFailure = instruction.string().get("fail", DEFAULT_MESSAGE_ON_FAILURE);
        final Argument<String> messageOnSuccess = instruction.string().get("success", DEFAULT_MESSAGE_ON_SUCCESS);
        final PlaceholderTestAction placeholderTest = new PlaceholderTestAction(loggerFactory.create(PlaceholderTestAction.class), instruction.getID(),
                placeholderManager, placeholderToTest, expectedValue, testIndependently, messageOnFailure, messageOnSuccess);
        return new NullableActionAdapter(placeholderTest);
    }
}
