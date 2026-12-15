package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;

import java.util.Optional;

/**
 * Creates {@link ActionTestAction}s from instructions.
 */
public class ActionTestActionFactory extends AbstractTestActionFactory {

    /**
     * The default failure message.
     */
    private static final String DEFAULT_MESSAGE_ON_FAILURE = "Test ''{0}'' on action ''{1}'' failed to change condition ''{2}'' (value remained ''{3}'').";

    /**
     * The default success message.
     */
    private static final String DEFAULT_MESSAGE_ON_SUCCESS = "Test ''{0}'' on action ''{1}'' successfully changed condition ''{2}'' from ''{3}'' to ''{4}''.";

    /**
     * The manager used to execute actions.
     */
    private final ActionManager actionManager;

    /**
     * The manager used to evaluate conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * Creates the factory.
     *
     * @param loggerFactory    the factory used to create a logger for tests
     * @param actionManager    the manager used to execute actions
     * @param conditionManager the manager used to evaluate conditions
     */
    public ActionTestActionFactory(final BetonQuestLoggerFactory loggerFactory, final ActionManager actionManager,
                                   final ConditionManager conditionManager) {
        super(loggerFactory);
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
    }

    @Override
    protected NullableActionAdapter parse(final Instruction instruction) throws QuestException {
        final Argument<ActionIdentifier> actionToTest = instruction.identifier(ActionIdentifier.class).get();
        final Argument<ConditionIdentifier> conditionToTest = instruction.identifier(ConditionIdentifier.class).get();
        final Optional<Argument<ActionIdentifier>> resetAction = instruction.identifier(ActionIdentifier.class).get("reset");
        final TestArguments testArguments = parseTestArguments(instruction, DEFAULT_MESSAGE_ON_FAILURE, DEFAULT_MESSAGE_ON_SUCCESS);
        final ActionTestAction actionTest = new ActionTestAction(loggerFactory.create(ActionTestAction.class), instruction.getID(), actionManager,
                conditionManager, actionToTest, conditionToTest, testArguments.testIndependently(), testArguments.succeedSilently(),
                testArguments.testMessages(), resetAction.orElse(null));
        return new NullableActionAdapter(actionTest);
    }
}
