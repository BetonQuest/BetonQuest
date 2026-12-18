package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.section.multi.MultiConfiguration;
import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.betonquest.betonquest.util.math.LegacyMathConverter;
import org.bukkit.configuration.InvalidConfigurationException;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Migrates the legacy math placeholder to function definitions and function placeholders.
 */
public class MathToFunction implements QuestMigration {

    /**
     * The name prefix of the legacy math placeholder.
     */
    private static final String MATH_PREFIX = "math.calc";

    /**
     * The section containing the function definitions.
     */
    private static final String FUNCTIONS_SECTION = "functions";

    /**
     * The file containing the generated function definitions.
     */
    private static final String GENERATED_FUNCTIONS_FILE = "generated_functions.yml";

    /**
     * The prefix of the created function identifiers.
     */
    private static final String FUNCTION_ID_PREFIX = "math_";

    /**
     * The converter for legacy math expressions.
     */
    private final LegacyMathConverter converter;

    /**
     * Creates a new math to function migrator.
     */
    public MathToFunction() {
        this.converter = new LegacyMathConverter();
    }

    @Override
    public void migrate(final Quest quest) throws InvalidConfigurationException {
        final MultiConfiguration config = quest.getQuestConfig();
        final Map<String, String> definitions = new LinkedHashMap<>();
        final List<String> errors = new ArrayList<>();
        replacePlaceholders(config, MATH_PREFIX, placeholder -> {
            final String content = placeholder.substring(1, placeholder.length() - 1);
            final String mathPlaceholder = content.substring(getTypeStart(content));
            if (!isMathPlaceholder(mathPlaceholder)) {
                return placeholder;
            }
            try {
                return "%" + convert(config, definitions, extractExpression(mathPlaceholder)) + "%";
            } catch (final QuestException e) {
                errors.add("'%s': %s".formatted(placeholder, e.getMessage()));
                return placeholder;
            }
        });
        if (!errors.isEmpty()) {
            throw new InvalidConfigurationException("Could not migrate math placeholders: " + String.join(", ", errors));
        }
        if (definitions.isEmpty()) {
            return;
        }
        final ConfigAccessor generatedFunctions;
        try {
            generatedFunctions = quest.getOrCreateConfigAccessor(GENERATED_FUNCTIONS_FILE);
        } catch (final FileNotFoundException e) {
            throw new InvalidConfigurationException("Could not create generated functions file", e);
        }
        for (final Map.Entry<String, String> definition : definitions.entrySet()) {
            final String functionPath = FUNCTIONS_SECTION + "." + definition.getKey();
            config.set(functionPath, definition.getValue());
            config.associateWith(functionPath, generatedFunctions.getConfig());
        }
    }

    private String convert(final MultiConfiguration config, final Map<String, String> definitions, final String expression) throws QuestException {
        final Map.Entry<String, List<String>> function = converter.extractFunctionDefinition(expression.replace("\\%", "%"));
        final String identifier = nextFreeIdentifier(config, definitions);
        definitions.put(identifier, function.getKey());
        final StringBuilder call = new StringBuilder("function.").append(identifier);
        if (function.getValue().isEmpty()) {
            call.append(".0");
        }
        for (final String placeholder : function.getValue()) {
            final String argument = isMathPlaceholder(placeholder)
                    ? convert(config, definitions, extractExpression(placeholder)) : placeholder;
            call.append(".{%").append(argument).append("%}");
        }
        return call.toString();
    }

    private boolean isMathPlaceholder(final String placeholder) {
        final String placeholderName = placeholder.substring(getTypeStart(placeholder));
        return placeholderName.startsWith(MATH_PREFIX + ":") || placeholderName.startsWith(MATH_PREFIX + "\\:");
    }

    private String extractExpression(final String placeholder) {
        final String placeholderName = placeholder.substring(getTypeStart(placeholder));
        final int separatorLength = placeholderName.startsWith(MATH_PREFIX + "\\:") ? 2 : 1;
        return placeholderName.substring(MATH_PREFIX.length() + separatorLength);
    }

    private int getTypeStart(final String content) {
        for (int index = 0; index < content.length(); index++) {
            if (content.charAt(index) == '\\') {
                index++;
            } else if (content.charAt(index) == '>') {
                return index + 1;
            }
        }
        return 0;
    }

    private String nextFreeIdentifier(final MultiConfiguration config, final Map<String, String> definitions) {
        int number = definitions.size() + 1;
        while (config.contains(FUNCTIONS_SECTION + "." + FUNCTION_ID_PREFIX + number)
                || definitions.containsKey(FUNCTION_ID_PREFIX + number)) {
            number++;
        }
        return FUNCTION_ID_PREFIX + number;
    }

}
