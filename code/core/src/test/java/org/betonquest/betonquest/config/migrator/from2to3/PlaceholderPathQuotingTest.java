package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.config.quest.QuestFixture;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Tests quoting paths in placeholder instructions.
 */
class PlaceholderPathQuotingTest extends QuestFixture {

    private static Stream<Arguments> placeholder_types() {
        return Stream.of(
                Arguments.of("constant", "translate"),
                Arguments.of("translate", "constant")
        );
    }

    @ParameterizedTest
    @MethodSource("placeholder_types")
    void quote_placeholder_paths(final String placeholderName, final String otherPlaceholderName) throws IOException, InvalidConfigurationException {
        original.loadFromString(placeholderTypeConfig(placeholderName, otherPlaceholderName));
        final Quest quest = setupQuest("actions.yml");
        new PlaceholderPathQuoting(placeholderName).migrate(quest);
        quest.saveAll();
        expected.loadFromString(placeholderTypeExpectedConfig(placeholderName, otherPlaceholderName));
        checkAssertion(quest, "actions.yml");
    }

    private String placeholderTypeConfig(final String placeholderName, final String otherPlaceholderName) {
        return """
                actions:
                  simple: 'notify %@placeholder@.name%'
                  nested: 'notify %@placeholder@.nested.name%'
                  package: 'notify %OtherPackage>@placeholder@.nested.name%'
                  already_quoted: 'notify %@placeholder@.{nested.name}%'
                  partial_quotes: 'notify %@placeholder@.{nested name}.value%'
                  other: 'notify %@other@.nested.name%'
                """.replace("@placeholder@", placeholderName).replace("@other@", otherPlaceholderName);
    }

    private String placeholderTypeExpectedConfig(final String placeholderName, final String otherPlaceholderName) {
        return """
                actions:
                  simple: 'notify %@placeholder@.{name}%'
                  nested: 'notify %@placeholder@.{nested.name}%'
                  package: 'notify %OtherPackage>@placeholder@.{nested.name}%'
                  already_quoted: 'notify %@placeholder@.{nested.name}%'
                  partial_quotes: 'notify %@placeholder@.{{nested name}.value}%'
                  other: 'notify %@other@.nested.name%'
                """.replace("@placeholder@", placeholderName).replace("@other@", otherPlaceholderName);
    }
}