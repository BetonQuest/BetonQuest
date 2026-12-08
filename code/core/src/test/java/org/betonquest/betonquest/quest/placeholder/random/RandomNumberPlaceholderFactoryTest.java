package org.betonquest.betonquest.quest.placeholder.random;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.NoID;
import org.betonquest.betonquest.api.instruction.InstructionMock;
import org.betonquest.betonquest.api.instruction.PlaceholderInstruction;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholder;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link RandomNumberPlaceholderFactory}.
 */
class RandomNumberPlaceholderFactoryTest {

    @Test
    void absent_decimal_flag_returns_whole_number() throws QuestException {
        final PlayerlessPlaceholder placeholder = parse("%randomnumber.{4.567}.{4.567}%");

        assertEquals("4", placeholder.getValue(), "Missing decimal flag must produce a whole number.");
    }

    @Test
    void undefined_decimal_flag_returns_unrounded_fraction() throws QuestException {
        final PlayerlessPlaceholder placeholder = parse("%randomnumber.{4.567}.{4.567}.decimal%");

        assertEquals("4.567", placeholder.getValue(), "Bare decimal flag must preserve the fractional value.");
    }

    @Test
    void decimal_flag_value_controls_fraction_precision() throws QuestException {
        final PlayerlessPlaceholder placeholder = parse("%randomnumber.{4.567}.{4.567}.decimal:2%");

        assertEquals("4.57", placeholder.getValue(), "Decimal flag value must control the output precision.");
    }

    @Test
    void legacy_whole_number_syntax_is_rejected() {
        assertThrows(QuestException.class, () -> parse("%randomnumber.whole.0~10%"));
    }

    @Test
    void legacy_decimal_syntax_is_rejected() {
        assertThrows(QuestException.class, () -> parse("%randomnumber.decimal~2.4.567~4.567%"));
    }

    private PlayerlessPlaceholder parse(final String instruction) throws QuestException {
        final QuestPackage pack = mock(QuestPackage.class);
        final InstructionMock parsers = new InstructionMock(pack, "placeholder");
        final PlaceholderInstruction placeholderInstruction = new PlaceholderInstruction(
                mock(PlaceholderManager.class), mock(QuestPackageManager.class), pack, new NoID(pack), parsers.getParsers(), instruction);
        return new RandomNumberPlaceholderFactory().parsePlayerless(placeholderInstruction);
    }
}
