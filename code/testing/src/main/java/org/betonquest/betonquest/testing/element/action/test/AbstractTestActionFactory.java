package org.betonquest.betonquest.testing.element.action.test;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.quest.action.PlayerActionFactory;
import org.betonquest.betonquest.api.quest.action.PlayerlessAction;
import org.betonquest.betonquest.api.quest.action.PlayerlessActionFactory;

/**
 * Base class for test action factories.
 */
public abstract class AbstractTestActionFactory implements PlayerActionFactory, PlayerlessActionFactory {

    /**
     * The value of the independent flag if it is set but no explicit value is defined.
     */
    public static final boolean DEFAULT_FLAGGED_TEST_INDEPENDENTLY = true;

    /**
     * The value of the succeedSilently flag if it is set but no explicit value is defined.
     */
    public static final boolean DEFAULT_FLAGGED_SUCCEED_SILENTLY = true;

    /**
     * The logger factory to create loggers for test actions.
     */
    protected final BetonQuestLoggerFactory loggerFactory;

    /**
     * Creates the factory.
     *
     * @param loggerFactory the logger factory to create loggers for test actions
     */
    protected AbstractTestActionFactory(final BetonQuestLoggerFactory loggerFactory) {
        this.loggerFactory = loggerFactory;
    }

    @Override
    public final PlayerAction parsePlayer(final Instruction instruction) throws QuestException {
        return parse(instruction);
    }

    @Override
    public final PlayerlessAction parsePlayerless(final Instruction instruction) throws QuestException {
        return parse(instruction);
    }

    /**
     * Parses the arguments common to test actions.
     *
     * @param instruction             the instruction to parse
     * @param defaultMessageOnFailure the default failure message
     * @param defaultMessageOnSuccess the default success message
     * @return the common test arguments
     * @throws QuestException if the instruction is invalid
     */
    protected final TestArguments parseTestArguments(final Instruction instruction, final String defaultMessageOnFailure,
                                                     final String defaultMessageOnSuccess) throws QuestException {
        final FlagArgument<Boolean> testIndependently = instruction.bool().getFlag("independent", DEFAULT_FLAGGED_TEST_INDEPENDENTLY);
        final FlagArgument<Boolean> succeedSilently = instruction.bool().getFlag("silent", DEFAULT_FLAGGED_SUCCEED_SILENTLY);
        final Argument<String> messageOnFailure = instruction.string().get("fail", defaultMessageOnFailure);
        final Argument<String> messageOnSuccess = instruction.string().get("success", defaultMessageOnSuccess);
        return new TestArguments(testIndependently, succeedSilently, new TestMessages(messageOnFailure, messageOnSuccess));
    }

    /**
     * Parses a specific test action.
     *
     * @param instruction the instruction to parse
     * @return the parsed action
     * @throws QuestException if the instruction is invalid
     */
    protected abstract NullableActionAdapter parse(Instruction instruction) throws QuestException;

    /**
     * Common arguments for test actions.
     *
     * @param testIndependently whether to test independently of the profile
     * @param succeedSilently   whether to succeed silently
     * @param testMessages      the messages to log when the test succeeds or fails
     */
    protected record TestArguments(FlagArgument<Boolean> testIndependently, FlagArgument<Boolean> succeedSilently,
                                   TestMessages testMessages) {

    }
}
