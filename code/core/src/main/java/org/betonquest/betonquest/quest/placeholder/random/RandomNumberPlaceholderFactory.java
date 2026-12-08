package org.betonquest.betonquest.quest.placeholder.random;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.FlagState;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.placeholder.NullablePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholderFactory;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Factory for creating a random number placeholder.
 */
public class RandomNumberPlaceholderFactory implements PlayerPlaceholderFactory, PlayerlessPlaceholderFactory {

    /**
     * Creates a new {@link RandomNumberPlaceholderFactory}.
     */
    public RandomNumberPlaceholderFactory() {
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        return parseInstruction(instruction);
    }

    @Override
    public PlayerlessPlaceholder parsePlayerless(final Instruction instruction) throws QuestException {
        return parseInstruction(instruction);
    }

    private NullablePlaceholderAdapter parseInstruction(final Instruction instruction) throws QuestException {
        final Argument<Number> low = parseNewArgument(instruction.nextElement(), instruction);
        final Argument<Number> high = parseNewArgument(instruction.nextElement(), instruction);
        final FlagArgument<Number> decimal = instruction.number().getFlag("decimal", -1);
        final FlagState decimalState = decimal.getState();
        final Number decimalValue = decimal.getValue(null).orElse(0);
        final double decimalAmount = decimalValue.doubleValue();
        if (decimalAmount < -1 || decimalAmount > Integer.MAX_VALUE || decimalAmount != Math.floor(decimalAmount)) {
            throw new QuestException("Decimal places for random number placeholder must be an integer greater than or equal to -1");
        }
        final int decimalPlaces = (int) decimalAmount;
        final boolean fractional = decimalState != FlagState.ABSENT && decimalPlaces != 0;
        return new NullablePlaceholderAdapter(new RandomNumberPlaceholder(ThreadLocalRandom.current(), low, high, fractional, getFormat(decimalPlaces)));
    }

    private Argument<Number> parseNewArgument(final String start, final Instruction instruction) throws QuestException {
        if (start.startsWith("{")) {
            return parseToArgument(start, instruction);
        }
        return instruction.chainForArgument(start).number().get();
    }

    @Nullable
    private DecimalFormat getFormat(final int amount) {
        if (amount > 0) {
            return new DecimalFormat("#." + "#".repeat(amount), DecimalFormatSymbols.getInstance(Locale.ROOT));
        }
        return null;
    }

    private Argument<Number> parseToArgument(final String start, final Instruction instruction) throws QuestException {
        final StringBuilder builder = new StringBuilder();
        builder.append(start.substring(1)).append('.');
        while (true) {
            final String current = instruction.nextElement();
            if (current.endsWith("}")) {
                builder.append(current, 0, current.indexOf('}'));
                final String argument = builder.toString();
                final String argumentInstruction = isNumber(argument) ? argument : "%" + argument + "%";
                return instruction.chainForArgument(argumentInstruction).number().get();
            }
            builder.append(current).append('.');
        }
    }

    private boolean isNumber(final String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (final NumberFormatException e) {
            return false;
        }
    }
}
