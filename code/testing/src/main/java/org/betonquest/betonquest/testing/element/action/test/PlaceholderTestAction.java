package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableAction;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * An action that tests a placeholder's resolved value.
 */
public class PlaceholderTestAction implements NullableAction {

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
     * The manager used to resolve placeholders.
     */
    private final PlaceholderManager placeholderManager;

    /**
     * The placeholder to resolve.
     */
    private final Argument<PlaceholderIdentifier> placeholderToTest;

    /**
     * The expected placeholder value.
     */
    private final Argument<String> expectedValue;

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
     * <code>{0}</code> is the test identifier, <code>{1}</code> is the placeholder identifier,
     * <code>{2}</code> is the expected value, and <code>{3}</code> is the actual value.
     */
    private final Argument<String> messageOnFailure;

    /**
     * The message to log when the test succeeds. Supports {@link MessageFormat} placeholders:
     * <code>{0}</code> is the test identifier and <code>{1}</code> is the placeholder identifier.
     */
    private final Argument<String> messageOnSuccess;

    /**
     * Creates a placeholder test.
     *
     * @param log                the logger to use for test results
     * @param testIdentifier     the identifier of this test
     * @param placeholderManager the manager used to resolve placeholders
     * @param placeholderToTest  the placeholder to resolve
     * @param expectedValue      the expected placeholder value
     * @param testIndependently  whether to test independently of the profile
     * @param messageOnFailure   the message to log when the test fails
     * @param messageOnSuccess   the message to log when the test succeeds
     */
    public PlaceholderTestAction(final BetonQuestLogger log, final Identifier testIdentifier, final PlaceholderManager placeholderManager,
                                 final Argument<PlaceholderIdentifier> placeholderToTest, final Argument<String> expectedValue,
                                 final FlagArgument<Boolean> testIndependently, final Argument<String> messageOnFailure,
                                 final Argument<String> messageOnSuccess) {
        this.log = log;
        this.testIdentifier = testIdentifier;
        this.placeholderManager = placeholderManager;
        this.placeholderToTest = placeholderToTest;
        this.expectedValue = expectedValue;
        this.testIndependently = testIndependently;
        this.messageOnFailure = messageOnFailure;
        this.messageOnSuccess = messageOnSuccess;
    }

    @Override
    public void execute(@Nullable final Profile profile) throws QuestException {
        final boolean independent = testIndependently.getValue(profile).orElse(DEFAULT_TEST_INDEPENDENTLY);
        if (!independent && profile == null) {
            log.error(MessageFormat.format(MESSAGE_TEST_SKIPPED, testIdentifier));
            return;
        }
        final Profile profileToUse = independent ? null : profile;
        final PlaceholderIdentifier placeholderIdentifier = placeholderToTest.getValue(profileToUse);
        final String expected = expectedValue.getValue(profileToUse);
        final String actual = placeholderManager.getValue(placeholderIdentifier.getPackage(), "%" + placeholderIdentifier.get() + "%", profileToUse);
        if (actual.equals(expected)) {
            log.info(MessageFormat.format(messageOnSuccess.getValue(profileToUse), testIdentifier, placeholderIdentifier));
            return;
        }
        log.error(MessageFormat.format(messageOnFailure.getValue(profileToUse), testIdentifier, placeholderIdentifier, expected, actual));
    }
}
