package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.service.condition.ConditionManager;

/**
 * The factory to create {@link ConditionTestAction}s from {@link Instruction}s.
 */
public class ConditionTestActionFactory extends AbstractTestActionFactory {

    /**
     * The default message to log on test failure.
     */
    public static final String DEFAULT_MESSAGE_ON_FAILURE = "Test ''{0}'' on condition ''{1}'' failed. Expected ''{2}'', but was ''{3}''";

    /**
     * The default message to log when the test succeeds.
     */
    public static final String DEFAULT_MESSAGE_ON_SUCCESS = "Test ''{0}'' on condition ''{1}'' succeeded.";

    /**
     * If the optional expected value is not set, this is the default value.
     */
    public static final boolean DEFAULT_EXPECTED_VALUE = true;

    /**
     * The condition manager to evaluate conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * Sole constructor.
     *
     * @param loggerFactory    the logger factory to create a logger for the {@link ConditionTestAction}
     * @param conditionManager the condition manager to evaluate conditions
     */
    public ConditionTestActionFactory(final BetonQuestLoggerFactory loggerFactory, final ConditionManager conditionManager) {
        super(loggerFactory);
        this.conditionManager = conditionManager;
    }

    @Override
    protected NullableActionAdapter parse(final Instruction instruction) throws QuestException {
        final Argument<ConditionIdentifier> conditionIdentifier = instruction.identifier(ConditionIdentifier.class).get();
        final Argument<Boolean> expectedValue = instruction.bool().get("expected", DEFAULT_EXPECTED_VALUE);
        final TestArguments testArguments = parseTestArguments(instruction, DEFAULT_MESSAGE_ON_FAILURE, DEFAULT_MESSAGE_ON_SUCCESS);
        final ConditionTestAction testConditionAction = new ConditionTestAction(loggerFactory.create(ConditionTestAction.class), instruction.getID(), conditionManager,
                conditionIdentifier, expectedValue, testArguments.testIndependently(), testArguments.succeedSilently(), testArguments.testMessages());
        return new NullableActionAdapter(testConditionAction);
    }
}
