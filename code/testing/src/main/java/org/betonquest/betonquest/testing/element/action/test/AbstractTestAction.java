package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.Identifier;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableAction;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;

/**
 * Base class for test actions that may require a profile.
 */
public abstract class AbstractTestAction implements NullableAction {

    /**
     * The message to log when a test is skipped due to a missing profile.
     */
    public static final String MESSAGE_TEST_SKIPPED = "Test ''{0}'' skipped due to profile missing.";

    /**
     * If the {@code independent} flag is not set, this is the default value.
     */
    public static final boolean DEFAULT_TEST_INDEPENDENTLY = false;

    /**
     * The logger to use for test results.
     */
    protected final BetonQuestLogger log;

    /**
     * The identifier of this test.
     */
    protected final Identifier testIdentifier;

    /**
     * The messages to log when a test succeeds or fails.
     */
    protected final TestMessages testMessages;

    /**
     * If this argument is true, the test will succeed silently.
     */
    protected final FlagArgument<Boolean> succeedSilently;

    /**
     * If this argument is true, the condition will be tested independently of the profile if there is one.
     * <p>
     * Important to notice: this simultaneously narrows down the room for error.
     * While this is true, testing with a profile will ignore the profile.
     * However, if this is set to false, testing without a profile will automatically skip the test and log that failed
     * attempt.
     */
    private final FlagArgument<Boolean> testIndependently;

    /**
     * Creates a test action.
     *
     * @param log               the logger to use for test results
     * @param testIdentifier    the identifier of the test action itself for logging purposes
     * @param testIndependently whether to test independently of the profile
     * @param succeedSilently   whether to succeed silently
     * @param testMessages      the messages to log when a test succeeds or fails
     */
    protected AbstractTestAction(final BetonQuestLogger log, final Identifier testIdentifier,
                                 final FlagArgument<Boolean> testIndependently, final FlagArgument<Boolean> succeedSilently,
                                 final TestMessages testMessages) {
        this.log = log;
        this.testIdentifier = testIdentifier;
        this.testIndependently = testIndependently;
        this.succeedSilently = succeedSilently;
        this.testMessages = testMessages;
    }

    @Override
    public final void execute(@Nullable final Profile profile) throws QuestException {
        final boolean independent = testIndependently.getValue(profile).orElse(DEFAULT_TEST_INDEPENDENTLY);
        final boolean silent = succeedSilently.getValue(profile).orElse(false);
        if (!independent && profile == null) {
            if (!silent) {
                log.error(MessageFormat.format(MESSAGE_TEST_SKIPPED, testIdentifier));
            }
            return;
        }
        executeTest(independent ? null : profile);
    }

    /**
     * Executes the specific test using the selected profile.
     *
     * @param profile the profile to use for the test, or {@code null} if it runs independently
     * @throws QuestException if the test cannot be executed
     */
    protected abstract void executeTest(@Nullable Profile profile) throws QuestException;
}
