package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableAction;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.jetbrains.annotations.Nullable;

/**
 * An action that tests a placeholder's resolved value.
 */
public class PlaceholderTestAction implements NullableAction {

    /**
     * The logger to use for test results.
     */
    private final BetonQuestLogger logger;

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
     * The message to log when the test fails.
     */
    private final Argument<String> messageOnFailure;

    /**
     * The message to log when the test succeeds.
     */
    private final Argument<String> messageOnSuccess;

    /**
     * Creates a placeholder test.
     *
     * @param logger             the logger to use for test results
     * @param testIdentifier     the identifier of this test
     * @param placeholderManager the manager used to resolve placeholders
     * @param placeholderToTest  the placeholder to resolve
     * @param expectedValue      the expected placeholder value
     * @param messageOnFailure   the message to log when the test fails
     * @param messageOnSuccess   the message to log when the test succeeds
     */
    public PlaceholderTestAction(final BetonQuestLogger logger, final Identifier testIdentifier, final PlaceholderManager placeholderManager,
                                 final Argument<PlaceholderIdentifier> placeholderToTest, final Argument<String> expectedValue,
                                 final Argument<String> messageOnFailure, final Argument<String> messageOnSuccess) {
        this.logger = logger;
        this.testIdentifier = testIdentifier;
        this.placeholderManager = placeholderManager;
        this.placeholderToTest = placeholderToTest;
        this.expectedValue = expectedValue;
        this.messageOnFailure = messageOnFailure;
        this.messageOnSuccess = messageOnSuccess;
    }

    @Override
    public void execute(@Nullable final Profile profile) throws QuestException {
        final PlaceholderIdentifier placeholderIdentifier = placeholderToTest.getValue(profile);
        final String expected = expectedValue.getValue(profile);
        final String actual = placeholderManager.getValue(placeholderIdentifier.getPackage(), "%" + placeholderIdentifier.get() + "%", profile);
        if (actual.equals(expected)) {
            logger.info(messageOnSuccess.getValue(profile).formatted(testIdentifier, placeholderIdentifier));
            return;
        }
        logger.error(messageOnFailure.getValue(profile).formatted(testIdentifier, placeholderIdentifier, expected, actual));
    }
}