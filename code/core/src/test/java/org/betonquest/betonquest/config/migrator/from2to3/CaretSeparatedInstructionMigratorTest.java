package org.betonquest.betonquest.config.migrator.from2to3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaretSeparatedInstructionMigratorTest {

    @Test
    void split_instructions_returns_empty_list_for_empty_content() {
        assertEquals(List.of(), CaretSeparatedInstructionMigrator.splitInstructions(""), "Should remain empty.");
    }

    @Test
    void split_instructions_returns_single_instruction_without_caret() {
        assertEquals(List.of("tag add beton"), CaretSeparatedInstructionMigrator.splitInstructions("tag add beton"), "Should remain single instruction.");
    }

    @Test
    void split_instructions_splits_caret_separated_instructions() {
        assertEquals(List.of("tag add beton", "tag add quest", "item diamond"),
                CaretSeparatedInstructionMigrator.splitInstructions("^tag add beton ^tag add quest ^item diamond"), "Should split caret separated instructions correctly.");
    }
}
