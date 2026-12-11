package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * The test action allows for unit-test-like validation of conditions in the betonquest script itself and
 * therefore allows for more robust testing outside the codebase.
 * <br> <br>
 * It offers to define an expected value as well as messages for logging purposes on fail.
 */
public class ConditionTestAction extends AbstractTestAction {

    /**
     * The condition identifier of the condition to validate.
     * <br> <br>
     */
    private final Argument<ConditionIdentifier> conditionToValidate;

    /**
     * The expected value of the condition to compare against.
     * <br> <br>
     * A mismatch is considered a failed test.
     */
    private final Argument<Boolean> expectedValue;

    /**
     * The condition manager to validate conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * Creates a new test action.
     *
     * @param log                 the logger to use for logging test results
     * @param testIdentifier      the identifier of the test action itself for logging purposes
     * @param conditionManager    the condition manager to validate conditions
     * @param conditionToValidate the condition to validate
     * @param expectedValue       the expected value of the condition
     * @param testIndependently   whether to test the condition independently of the profile
     * @param testMessages        the messages to log when the test succeeds or fails
     */
    public ConditionTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final ConditionManager conditionManager,
                               final Argument<ConditionIdentifier> conditionToValidate, final Argument<Boolean> expectedValue,
                               final FlagArgument<Boolean> testIndependently, final TestMessages testMessages) {
        super(log, testIdentifier, testIndependently, testMessages);
        this.conditionManager = conditionManager;
        this.conditionToValidate = conditionToValidate;
        this.expectedValue = expectedValue;
    }

    @Override
    protected void executeTest(@Nullable final Profile profileToUse) throws QuestException {
        final ConditionIdentifier conditionIdentifier = conditionToValidate.getValue(profileToUse);
        final boolean expected = expectedValue.getValue(profileToUse);
        final boolean actual = conditionManager.test(profileToUse, conditionIdentifier);
        if (actual == expected) {
            final String successMessage = testMessages.messageOnSuccess().getValue(profileToUse);
            log.info(MessageFormat.format(successMessage, testIdentifier, conditionIdentifier));
            return;
        }
        final String failureMessage = testMessages.messageOnFailure().getValue(profileToUse);
        log.error(MessageFormat.format(failureMessage, testIdentifier, conditionIdentifier, expected, actual));
    }
}
