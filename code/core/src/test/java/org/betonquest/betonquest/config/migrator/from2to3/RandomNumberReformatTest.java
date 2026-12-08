package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.config.quest.QuestFixture;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * Tests for {@link RandomNumberReformat}.
 */
class RandomNumberReformatTest extends QuestFixture {

    @Test
    void migrate_random_number_placeholders() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  whole: 'notify %randomnumber.whole.0~10%'
                  decimal: 'notify %randomnumber.decimal.3.3~112%'
                  precision: 'notify %randomnumber.decimal~2.1.5~10.25%'
                  zeroPrecision: 'notify %randomnumber.decimal~0.0~1%'
                  nested: 'notify %randomnumber.decimal~1.0~{location.y}%'
                  unchanged: 'notify %randomnumber.other.0~10%'
                  list:
                    - 'notify %randomnumber.whole.{location.x}~{location.y}%'
                """);
        final Quest quest = setupQuest("actions.yml");
        new RandomNumberReformat().migrate(quest);
        quest.saveAll();
        expected.loadFromString("""
                actions:
                  whole: 'notify %randomnumber.0.10%'
                  decimal: 'notify %randomnumber.{3.3}.112.decimal%'
                  precision: 'notify %randomnumber.{1.5}.{10.25}.decimal:2%'
                  zeroPrecision: 'notify %randomnumber.0.1.decimal%'
                  nested: 'notify %randomnumber.0.{location.y}.decimal:1%'
                  unchanged: 'notify %randomnumber.other.0~10%'
                  list:
                    - 'notify %randomnumber.{location.x}.{location.y}%'
                """);
        checkAssertion(quest, "actions.yml");
    }
}
