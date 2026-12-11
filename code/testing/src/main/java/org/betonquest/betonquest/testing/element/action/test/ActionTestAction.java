package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableAction;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * An action that tests whether another action changes a condition's value.
 */
public class ActionTestAction implements NullableAction {

    /**
     * The logger to use for test results.
     */
    private final BetonQuestLogger log;

    /**
     * The identifier of this test.
     */
    private final Identifier testIdentifier;

    /**
     * The manager used to execute actions.
     */
    private final ActionManager actionManager;

    /**
     * The manager used to evaluate conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * The action to execute.
     */
    private final Argument<ActionIdentifier> actionToTest;

    /**
     * The condition used to verify the action's effect.
     */
    private final Argument<ConditionIdentifier> conditionToTest;

    /**
     * The message to log when the test fails. Supports {@link MessageFormat} placeholders:
     * <code>{0}</code> is the test identifier, <code>{1}</code> is the action identifier,
     * <code>{2}</code> is the condition identifier, <code>{3}</code> is its initial value, and
     * <code>{4}</code> is its final value.
     */
    private final Argument<String> messageOnFailure;

    /**
     * The message to log when the test succeeds. Supports {@link MessageFormat} placeholders with the same arguments as
     * {@link #messageOnFailure}.
     */
    private final Argument<String> messageOnSuccess;

    /**
     * The optional action to execute after the test to restore the previous state.
     */
    @Nullable
    private final Argument<ActionIdentifier> resetAction;

    /**
     * Creates an action test.
     *
     * @param log              the logger to use for test results
     * @param testIdentifier   the identifier of this test
     * @param actionManager    the manager used to execute actions
     * @param conditionManager the manager used to evaluate conditions
     * @param actionToTest     the action to execute
     * @param conditionToTest  the condition used to verify the action's effect
     * @param messageOnFailure the message to log when the test fails
     * @param messageOnSuccess the message to log when the test succeeds
     * @param resetAction      the optional action to execute after the test
     */
    public ActionTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final ActionManager actionManager,
                            final ConditionManager conditionManager, final Argument<ActionIdentifier> actionToTest,
                            final Argument<ConditionIdentifier> conditionToTest,
                            final Argument<String> messageOnFailure, final Argument<String> messageOnSuccess,
                            @Nullable final Argument<ActionIdentifier> resetAction) {
        this.log = log;
        this.testIdentifier = testIdentifier;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.actionToTest = actionToTest;
        this.conditionToTest = conditionToTest;
        this.messageOnFailure = messageOnFailure;
        this.messageOnSuccess = messageOnSuccess;
        this.resetAction = resetAction;
    }

    @Override
    public void execute(@Nullable final Profile profile) throws QuestException {
        final ActionIdentifier actionIdentifier = actionToTest.getValue(profile);
        final ConditionIdentifier conditionIdentifier = conditionToTest.getValue(profile);
        final boolean initialValue = conditionManager.test(profile, conditionIdentifier);
        try {
            actionManager.run(profile, actionIdentifier);
            final boolean finalValue = conditionManager.test(profile, conditionIdentifier);
            if (initialValue == finalValue) {
                log.error(MessageFormat.format(messageOnFailure.getValue(profile), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            } else {
                log.info(MessageFormat.format(messageOnSuccess.getValue(profile), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            }
        } finally {
            if (resetAction != null) {
                actionManager.run(profile, resetAction.getValue(profile));
            }
        }
    }
}
