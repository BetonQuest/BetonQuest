package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.quest.action.PlayerActionFactory;
import org.betonquest.betonquest.api.quest.action.PlayerlessAction;
import org.betonquest.betonquest.api.quest.action.PlayerlessActionFactory;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;

import java.util.Optional;

/**
 * Creates {@link ActionTestAction}s from instructions.
 */
public class ActionTestActionFactory implements PlayerActionFactory, PlayerlessActionFactory {

    /**
     * The value of the independent flag if it set but no explicit value is defined.
     */
    public static final boolean DEFAULT_FLAGGED_TEST_INDEPENDENTLY = true;

    /**
     * The default failure message.
     */
    private static final String DEFAULT_MESSAGE_ON_FAILURE = "Test ''{0}'' on action ''{1}'' failed to change condition ''{2}'' (value remained ''{3}'').";

    /**
     * The default success message.
     */
    private static final String DEFAULT_MESSAGE_ON_SUCCESS = "Test ''{0}'' on action ''{1}'' successfully changed condition ''{2}'' from ''{3}'' to ''{4}''.";

    /**
     * The factory used to create a logger for tests.
     */
    private final BetonQuestLoggerFactory loggerFactory;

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
        this.loggerFactory = loggerFactory;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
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
        final Argument<ActionIdentifier> actionToTest = instruction.identifier(ActionIdentifier.class).get();
        final Argument<ConditionIdentifier> conditionToTest = instruction.identifier(ConditionIdentifier.class).get();
        final FlagArgument<Boolean> testIndependently = instruction.bool().getFlag("independent", DEFAULT_FLAGGED_TEST_INDEPENDENTLY);
        final Optional<Argument<ActionIdentifier>> resetAction = instruction.identifier(ActionIdentifier.class).get("reset");
        final Argument<String> messageOnFailure = instruction.string().get("fail", DEFAULT_MESSAGE_ON_FAILURE);
        final Argument<String> messageOnSuccess = instruction.string().get("success", DEFAULT_MESSAGE_ON_SUCCESS);
        final ActionTestAction actionTest = new ActionTestAction(loggerFactory.create(ActionTestAction.class), instruction.getID(), actionManager,
                conditionManager, actionToTest, conditionToTest, testIndependently, messageOnFailure, messageOnSuccess, resetAction.orElse(null));
        return new NullableActionAdapter(actionTest);
    }
}
