package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.config.quest.QuestFixture;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * Tests for {@link RandomNumberQuoting}.
 */
class RandomNumberQuotingTest extends QuestFixture {

    @Test
    void migrate_random_number_placeholder_boundaries() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  whole: 'notify %randomnumber.0.10%'
                  decimal: 'notify %randomnumber.{3.3}.112.decimal:2%'
                  nested: 'notify %randomnumber.0.{location.y}.decimal%'
                  both: 'notify %randomnumber.{location.x}.{point.reputation.amount}% and %randomnumber.-70.70%'
                  package: 'notify %OtherPackage>randomnumber.{location.x}.{point.reputation.amount}%'
                  migrated: 'notify %randomnumber.0.{%location.y%}.decimal%'
                  other: 'notify %point.{location.y}.amount%'
                  list:
                    - 'notify %randomnumber.{location.x}.{location.y}%'
                """);
        final Quest quest = setupQuest("actions.yml");
        new RandomNumberQuoting().migrate(quest);
        quest.saveAll();
        expected.loadFromString("""
                actions:
                  whole: 'notify %randomnumber.0.10%'
                  decimal: 'notify %randomnumber.{3.3}.112.decimal:2%'
                  nested: 'notify %randomnumber.0.{%location.y%}.decimal%'
                  both: 'notify %randomnumber.{%location.x%}.{%point.reputation.amount%}% and %randomnumber.-70.70%'
                  package: 'notify %OtherPackage>randomnumber.{%location.x%}.{%point.reputation.amount%}%'
                  migrated: 'notify %randomnumber.0.{%location.y%}.decimal%'
                  other: 'notify %point.{location.y}.amount%'
                  list:
                    - 'notify %randomnumber.{%location.x%}.{%location.y%}%'
                """);
        checkAssertion(quest, "actions.yml");
    }
}
