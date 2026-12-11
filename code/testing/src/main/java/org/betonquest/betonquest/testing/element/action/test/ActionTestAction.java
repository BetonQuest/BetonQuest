package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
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
     * The message to log when a test is skipped due to a missing profile.
     *
     * @see #testIndependently
     */
    public static final String MESSAGE_TEST_SKIPPED = "Test ''{0}'' skipped due to profile missing.";

    /**
     * If the {@link #testIndependently} flag is not set, this is the default value.
     */
    public static final boolean DEFAULT_TEST_INDEPENDENTLY = false;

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
     * If this argument is true, the condition will be tested independently of the profile if there is one.
     * <br> <br>
     * Important to notice: this simultaneously narrows down the room for error.
     * While this is true, testing with a profile will ignore the profile.
     * However, if this is set to false, testing without a profile will automatically skip the test and log that failed
     * attempt.
     */
    private final FlagArgument<Boolean> testIndependently;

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
     * @param log               the logger to use for test results
     * @param testIdentifier    the identifier of this test
     * @param actionManager     the manager used to execute actions
     * @param conditionManager  the manager used to evaluate conditions
     * @param actionToTest      the action to execute
     * @param conditionToTest   the condition used to verify the action's effect
     * @param testIndependently whether to test independently of the profile
     * @param messageOnFailure  the message to log when the test fails
     * @param messageOnSuccess  the message to log when the test succeeds
     * @param resetAction       the optional action to execute after the test
     */
    public ActionTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final ActionManager actionManager,
                            final ConditionManager conditionManager, final Argument<ActionIdentifier> actionToTest,
                            final Argument<ConditionIdentifier> conditionToTest, final FlagArgument<Boolean> testIndependently,
                            final Argument<String> messageOnFailure, final Argument<String> messageOnSuccess,
                            @Nullable final Argument<ActionIdentifier> resetAction) {
        this.log = log;
        this.testIdentifier = testIdentifier;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.actionToTest = actionToTest;
        this.conditionToTest = conditionToTest;
        this.testIndependently = testIndependently;
        this.messageOnFailure = messageOnFailure;
        this.messageOnSuccess = messageOnSuccess;
        this.resetAction = resetAction;
    }

    @Override
    public void execute(@Nullable final Profile profile) throws QuestException {
        final boolean independent = testIndependently.getValue(profile).orElse(DEFAULT_TEST_INDEPENDENTLY);
        if (!independent && profile == null) {
            log.error(MessageFormat.format(MESSAGE_TEST_SKIPPED, testIdentifier));
            return;
        }
        final Profile profileToUse = independent ? null : profile;
        final ActionIdentifier actionIdentifier = actionToTest.getValue(profileToUse);
        final ConditionIdentifier conditionIdentifier = conditionToTest.getValue(profileToUse);
        final boolean initialValue = conditionManager.test(profileToUse, conditionIdentifier);
        try {
            actionManager.run(profileToUse, actionIdentifier);
            final boolean finalValue = conditionManager.test(profileToUse, conditionIdentifier);
            if (initialValue == finalValue) {
                log.error(MessageFormat.format(messageOnFailure.getValue(profileToUse), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            } else {
                log.info(MessageFormat.format(messageOnSuccess.getValue(profileToUse), testIdentifier, actionIdentifier, conditionIdentifier, initialValue, finalValue));
            }
        } finally {
            if (resetAction != null) {
                actionManager.run(profileToUse, resetAction.getValue(profileToUse));
            }
        }
    }
}
