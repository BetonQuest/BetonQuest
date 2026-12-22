package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * An action that tests whether another action changes a condition's value.
 */
public class ActionTestAction extends AbstractTestAction {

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
     * The optional action to execute after the test to restore the previous state.
     */
    @Nullable
    private final Argument<ActionIdentifier> resetAction;

    /**
     * Creates an action test.
     *
     * @param log               the logger to use for test results
     * @param testIdentifier    the identifier of the test action itself for logging purposes
     * @param actionManager     the manager used to execute actions
     * @param conditionManager  the manager used to evaluate conditions
     * @param actionToTest      the action to execute
     * @param conditionToTest   the condition used to verify the action's effect
     * @param testIndependently whether to test independently of the profile
     * @param succeedSilently   whether to succeed silently
     * @param testMessages      the messages to log when the test succeeds or fails
     * @param resetAction       the optional action to execute after the test
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public ActionTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final ActionManager actionManager,
                            final ConditionManager conditionManager, final Argument<ActionIdentifier> actionToTest,
                            final Argument<ConditionIdentifier> conditionToTest, final FlagArgument<Boolean> testIndependently,
                            final FlagArgument<Boolean> succeedSilently, final TestMessages testMessages,
                            @Nullable final Argument<ActionIdentifier> resetAction) {
        super(log, testIdentifier, testIndependently, succeedSilently, testMessages);
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.actionToTest = actionToTest;
        this.conditionToTest = conditionToTest;
        this.resetAction = resetAction;
    }

    @Override
    protected void executeTest(@Nullable final Profile profileToUse) throws QuestException {
        final ActionIdentifier actionIdentifier = actionToTest.getValue(profileToUse);
        final ConditionIdentifier conditionIdentifier = conditionToTest.getValue(profileToUse);
        final boolean initialValue = conditionManager.test(profileToUse, conditionIdentifier);
        try {
            actionManager.run(profileToUse, actionIdentifier);
            final boolean finalValue = conditionManager.test(profileToUse, conditionIdentifier);
            if (initialValue == finalValue) {
                log.error(MessageFormat.format(testMessages.messageOnFailure().getValue(profileToUse), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            } else if (!succeedSilently.getValue(profileToUse).orElse(false)) {
                log.info(MessageFormat.format(testMessages.messageOnSuccess().getValue(profileToUse), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            }
        } finally {
            if (resetAction != null) {
                actionManager.run(profileToUse, resetAction.getValue(profileToUse));
            }
        }
    }
}
