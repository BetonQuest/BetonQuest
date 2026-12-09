package org.betonquest.betonquest.config.migrator.from2to3;

import java.util.ArrayList;
import java.util.List;

/**
 * Migrates caret-separated instructions to subsections.
 */
/* default */ final class CaretSeparatedInstructionMigrator {

    private CaretSeparatedInstructionMigrator() {
    }

    /* default */
    static List<String> splitInstructions(final String content) {
        if (content.isBlank()) {
            return new ArrayList<>();
        }
        final List<String> instructions = new ArrayList<>();
        final StringBuilder builder = new StringBuilder();
        final String[] parts = content.split(" ");
        for (final String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (part.startsWith("^")) {
                if (!builder.isEmpty()) {
                    instructions.add(builder.toString().trim());
                    builder.setLength(0);
                }
                builder.append(part.substring(1)).append(' ');
            } else {
                builder.append(part).append(' ');
            }
        }
        if (!builder.isEmpty()) {
            instructions.add(builder.toString().trim());
        }
        return instructions;
    }
}
