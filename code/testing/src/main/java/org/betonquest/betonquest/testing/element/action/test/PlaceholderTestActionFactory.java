package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;

/**
 * Creates {@link PlaceholderTestAction}s from instructions.
 */
public class PlaceholderTestActionFactory extends AbstractTestActionFactory {

    /**
     * The default failure message.
     */
    private static final String DEFAULT_MESSAGE_ON_FAILURE = "Test ''{0}'' on placeholder ''{1}'' failed. Expected ''{2}'', but was ''{3}''.";

    /**
     * The default success message.
     */
    private static final String DEFAULT_MESSAGE_ON_SUCCESS = "Test ''{0}'' on placeholder ''{1}'' succeeded.";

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
        super(loggerFactory);
        this.placeholderManager = placeholderManager;
    }

    @Override
    protected NullableActionAdapter parse(final Instruction instruction) throws QuestException {
        final Argument<PlaceholderIdentifier> placeholderToTest = instruction.identifier(PlaceholderIdentifier.class).get();
        final Argument<String> expectedValue = instruction.string().get();
        final TestArguments testArguments = parseTestArguments(instruction, DEFAULT_MESSAGE_ON_FAILURE, DEFAULT_MESSAGE_ON_SUCCESS);
        final PlaceholderTestAction placeholderTest = new PlaceholderTestAction(loggerFactory.create(PlaceholderTestAction.class), instruction.getID(),
                placeholderManager, placeholderToTest, expectedValue, testArguments.testIndependently(),
                testArguments.succeedSilently(), testArguments.testMessages());
        return new NullableActionAdapter(placeholderTest);
    }
}
