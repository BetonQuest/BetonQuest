package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * An action that tests a placeholder's resolved value.
 */
public class PlaceholderTestAction extends AbstractTestAction {

    /**
     * The manager used to resolve placeholders.
     */
    private final PlaceholderManager placeholderManager;

    /**
     * The placeholder to resolve.
     */
    private final Argument<PlaceholderIdentifier> placeholderToTest;

    /**
     * The expected placeholder value.
     * A mismatch is considered a failed test.
     */
    private final Argument<String> expectedValue;

    /**
     * Creates a placeholder test.
     *
     * @param log                the logger to use for test results
     * @param testIdentifier     the identifier of the test action itself for logging purposes
     * @param placeholderManager the manager used to resolve placeholders
     * @param placeholderToTest  the placeholder to resolve
     * @param expectedValue      the expected placeholder value
     * @param testIndependently  whether to test independently of the profile
     * @param succeedSilently    whether to succeed silently
     * @param testMessages       the messages to log when the test succeeds or fails
     */
    public PlaceholderTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final PlaceholderManager placeholderManager,
                                 final Argument<PlaceholderIdentifier> placeholderToTest, final Argument<String> expectedValue,
                                 final FlagArgument<Boolean> testIndependently, final FlagArgument<Boolean> succeedSilently,
                                 final TestMessages testMessages) {
        super(log, testIdentifier, testIndependently, succeedSilently, testMessages);
        this.placeholderManager = placeholderManager;
        this.placeholderToTest = placeholderToTest;
        this.expectedValue = expectedValue;
    }

    @Override
    protected void executeTest(@Nullable final Profile profileToUse) throws QuestException {
        final PlaceholderIdentifier placeholderIdentifier = placeholderToTest.getValue(profileToUse);
        final String expected = expectedValue.getValue(profileToUse);
        final String actual = placeholderManager.getValue(placeholderIdentifier.getPackage(), "%" + placeholderIdentifier.get() + "%", profileToUse);
        if (actual.equals(expected)) {
            if (!succeedSilently.getValue(profileToUse).orElse(false)) {
                log.info(MessageFormat.format(testMessages.messageOnSuccess().getValue(profileToUse), testIdentifier, placeholderIdentifier));
            }
            return;
        }
        log.error(MessageFormat.format(testMessages.messageOnFailure().getValue(profileToUse), testIdentifier, placeholderIdentifier, expected, actual));
    }
}
