package org.betonquest.betonquest.api.instruction;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.NoID;
import org.betonquest.betonquest.api.identifier.PlaceholderIdentifier;
import org.betonquest.betonquest.api.instruction.argument.ArgumentParsers;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.id.placeholder.PlaceholderIdentifierFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test the {@link PlaceholderInstruction}.
 */
@ExtendWith(MockitoExtension.class)
class PlaceholderInstructionTest {

    /**
     * Quest package of the schedule to test.
     */
    @Mock
    protected QuestPackage questPackage;

    private static Stream<Arguments> quotedInstructions() {
        return Stream.of(
                Arguments.of("%section.conditions.{my.deeply.nested.section}.select:random%",
                        List.of("section", "conditions", "my.deeply.nested.section", "select:random")),
                Arguments.of("%function.{demo.functions.test}.{%point.reputation.amount%}.{-1.1}%",
                        List.of("function", "demo.functions.test", "%point.reputation.amount%", "-1.1")),
                Arguments.of("%randomnumber.{some value}%",
                        List.of("randomnumber", "some value")),
                Arguments.of("%randomnumber.{outer {inner value}}%",
                        List.of("randomnumber", "outer inner value")),
                Arguments.of("%randomnumber.0.{%constant.{nested.value}%}.decimal:2%",
                        List.of("randomnumber", "0", "%constant.{nested.value}%", "decimal:2")),
                Arguments.of("%eval.player.\\%objective.placeholderStore.displayType\\%%",
                        List.of("eval", "player", "\\%objective", "placeholderStore", "displayType\\%")),
                Arguments.of("%sync.player.\\%objective.placeholderStore.displayType\\%%",
                        List.of("sync", "player", "\\%objective", "placeholderStore", "displayType\\%"))
        );
    }

    private static Stream<Arguments> invalidPlaceholdersWithSpaces() {
        return Stream.of(
                Arguments.of("%random number%"),
                Arguments.of("%random.{quoted value} outside%"),
                Arguments.of("%random.{unclosed value%"),
                Arguments.of("%random.{closed value}}%")
        );
    }

    private static Stream<Arguments> placeholdersWithQuotedSpaces() {
        return Stream.of(
                Arguments.of("%randomnumber.{some value}%", List.of("randomnumber", "some value")),
                Arguments.of("%randomnumber.{outer {inner value}}%", List.of("randomnumber", "outer inner value"))
        );
    }

    private PlaceholderInstruction createNoIDInstruction(final String instruction) throws QuestException {
        return new PlaceholderInstruction(mock(PlaceholderManager.class), mock(QuestPackageManager.class),
                questPackage, new NoID(questPackage), mock(ArgumentParsers.class), instruction);
    }

    @Test
    void placeholder_instruction_should_throw_exception_when_instruction_does_not_start_and_end_with_percent_character() {
        assertThrows(QuestException.class, () -> {
            createNoIDInstruction("instruction");
        }, "Should throw an exception");
    }

    @Test
    void placeholder_instruction_should_not_throw_exception_when_instruction_starts_and_ends_with_percent_character() {
        assertDoesNotThrow(() -> {
            createNoIDInstruction("%instruction%");
        }, "Should not throw an exception");
    }

    @Test
    void copy_should_return_new_placeholder_instruction_with_same_properties() throws QuestException {
        final PlaceholderInstruction original = createNoIDInstruction("%instruction%");
        final PlaceholderInstruction copy = original.copy();
        assertEquals(original.toString(), copy.toString(), "Should have the same instruction");
        assertEquals(original.getID(), copy.getID(), "Should have the same ID");
    }

    @Test
    void copy_with_new_id_should_return_new_placeholder_instruction_with_new_id() throws QuestException {
        final PlaceholderIdentifier placeholderID1 = mock(PlaceholderIdentifier.class);
        final PlaceholderIdentifier placeholderID2 = mock(PlaceholderIdentifier.class);
        final PlaceholderInstruction original = new PlaceholderInstruction(mock(PlaceholderManager.class), mock(QuestPackageManager.class),
                questPackage, placeholderID1, mock(ArgumentParsers.class), "%instruction%");
        final Instruction copy = original.copy(placeholderID2);
        assertEquals(original.toString(), copy.toString(), "Should have the same instruction");
        assertNotEquals(original.getID(), copy.getID(), "Should have different ID");
    }

    @Test
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    void parts_should_be_split_by_dot() throws QuestException {
        final PlaceholderInstruction instruction = createNoIDInstruction("%instruction.part1.part2%");
        assertTrue(instruction.hasNext(), "Should have more parts");
        assertEquals("part1", instruction.nextElement(), "Should return the next part");
        assertTrue(instruction.hasNext(), "Should have more parts");
        assertEquals("part2", instruction.nextElement(), "Should return the next part");
    }

    @ParameterizedTest
    @MethodSource("quotedInstructions")
    void parts_should_respect_curly_bracket_quoting(final String rawInstruction, final List<String> expectedParts) throws QuestException {
        final PlaceholderInstruction instruction = createNoIDInstruction(rawInstruction);
        assertEquals(expectedParts, instruction.getParts(), "Parts should be split by dots outside of quotes");
    }

    private PlaceholderIdentifier parsePlaceholderIdentifier(final String input) throws QuestException {
        return new PlaceholderIdentifierFactory(mock(QuestPackageManager.class)).parseIdentifier(questPackage, input);
    }

    @ParameterizedTest
    @MethodSource("placeholdersWithQuotedSpaces")
    void identifiers_should_allow_spaces_inside_balanced_curly_quotes(final String rawInstruction, final List<String> expectedParts) throws QuestException {
        final PlaceholderIdentifier identifier = parsePlaceholderIdentifier(rawInstruction);

        assertEquals(rawInstruction.substring(1, rawInstruction.length() - 1), identifier.get(),
                "Identifier should retain its quoted content");
        assertEquals(expectedParts, createNoIDInstruction(rawInstruction).getParts(),
                "Instruction parts should retain spaces inside quotes");
    }

    @Test
    void identifiers_should_preserve_separators_inside_curly_quotes() throws QuestException {
        final String rawInstruction = "%function.determineQuestStatus.{%condition.hasKillCreepersObjective%}.{<#ACCBFF>%objective.killCreepers.amount%/%objective.killCreepers.total% creepers}%";
        final PlaceholderIdentifier identifier = parsePlaceholderIdentifier(rawInstruction);

        assertEquals(rawInstruction.substring(1, rawInstruction.length() - 1), identifier.get(),
                "Identifier should retain separators inside quotes");
        assertEquals(questPackage, identifier.getPackage(), "Identifier should remain in the source package");
    }

    @Test
    void identifiers_should_not_escape_already_escaped_separators_inside_curly_quotes() throws QuestException {
        final PlaceholderIdentifier identifier = parsePlaceholderIdentifier("%function.{escaped\\>separator}%");

        assertEquals("function.{escaped>separator}", identifier.get(), "Escaped separator should be restored once");
    }

    @ParameterizedTest
    @MethodSource("invalidPlaceholdersWithSpaces")
    void identifiers_should_reject_spaces_outside_balanced_curly_quotes(final String rawInstruction) {
        assertThrows(QuestException.class, () -> parsePlaceholderIdentifier(rawInstruction),
                "Spaces outside balanced quotes should be rejected");
    }

    @Test
    void invalid_quoting_should_throw_exception() {
        assertThrows(QuestException.class, () -> createNoIDInstruction("%randomnumber.0.{unclosed%"),
                "Unbalanced quotes should not be tokenized");
    }

    @Test
    void should_reference_other_pack() throws QuestException {
        final QuestPackageManager packageManager = mock(QuestPackageManager.class);
        final QuestPackage otherPack = mock(QuestPackage.class);
        when(packageManager.getPackage("OtherPack")).thenReturn(otherPack);
        final PlaceholderIdentifierFactory factory = new PlaceholderIdentifierFactory(packageManager);
        final PlaceholderIdentifier placeholderIdentifier = factory.parseIdentifier(questPackage, "%OtherPack>instruction.part%");

        assertEquals(otherPack, placeholderIdentifier.getPackage(), "Cross package reference should resolve to correct pack");
        final PlaceholderInstruction instruction = new PlaceholderInstruction(mock(PlaceholderManager.class), packageManager,
                placeholderIdentifier.getPackage(), new NoID(placeholderIdentifier.getPackage()),
                mock(ArgumentParsers.class), placeholderIdentifier.readRawInstruction());
        assertEquals("instruction.part", instruction.toString(), "Instruction should not contain pack");
    }
}
