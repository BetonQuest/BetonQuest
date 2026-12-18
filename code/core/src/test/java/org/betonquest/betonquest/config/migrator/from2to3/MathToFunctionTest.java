package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.config.quest.QuestFixture;
import org.betonquest.betonquest.lib.config.DefaultConfigAccessorFactory;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link MathToFunction}.
 */
class MathToFunctionTest extends QuestFixture {

    @Test
    void migrate_math_placeholders_to_functions() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                functions:
                  math_1: 'f(a) = a'
                actions:
                  single: 'notify %math.calc:100*(15-point.reputation.amount)%'
                  order: 'notify %math.calc:objective.kill.left/objective.kill.total*100~2%'
                  constant: 'notify %math.calc:3+2%'
                  modulo: 'notify %math.calc:64\\%32%'
                  nested: 'notify %math.calc:{math.calc:5+var}*2%'
                  other: 'notify %point.reputation.amount%'
                  list:
                    - 'notify %math.calc:-{ph.some+placeholder}%'
                """);
        final Quest quest = setupQuest("actions.yml");
        new MathToFunction().migrate(quest);
        quest.saveAll();
        expected.loadFromString("""
                functions:
                  math_1: 'f(a) = a'
                  math_2: 'f(a) = 100*(15-a)'
                  math_3: 'f(a,b) = round(a/b*100,2)'
                  math_4: 'f(a) = 3+2'
                  math_5: 'f(a) = 64%32'
                  math_6: 'f(a) = a*2'
                  math_7: 'f(a) = 5+a'
                  math_8: 'f(a) = -a'
                actions:
                  single: 'notify %function.math_2.{%point.reputation.amount%}%'
                  order: 'notify %function.math_3.{%objective.kill.left%}.{%objective.kill.total%}%'
                  constant: 'notify %function.math_4.0%'
                  modulo: 'notify %function.math_5.0%'
                  nested: 'notify %function.math_6.{%function.math_7.{%var%}%}%'
                  other: 'notify %point.reputation.amount%'
                  list:
                    - 'notify %function.math_8.{%ph.some+placeholder%}%'
                """);
        checkMigratedConfig(quest);
        checkGeneratedFunctionsFile();
    }

    @Test
    void migrate_math_placeholders_with_escaped_colon() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  test: 'notify Test %math.calc\\:100*(15-10)%'
                """);
        final Quest quest = setupQuest("actions.yml");

        new MathToFunction().migrate(quest);
        quest.saveAll();

        assertEquals("notify Test %function.math_1.0%", loadFile("actions.yml").getString("actions.test"),
                "Escaped-colon math placeholder should be replaced with a function call");
        assertEquals("f(a) = 100*(15-10)", loadFile("generated_functions.yml").getString("functions.math_1"),
                "Generated function should contain the migrated expression");
    }

    @Test
    void migrate_package_qualified_math_placeholder() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  package: 'notify %OtherPackage>math.calc:3+2%'
                """);
        final Quest quest = setupQuest("actions.yml");

        new MathToFunction().migrate(quest);
        quest.saveAll();

        assertEquals("notify %function.math_1.0%", loadFile("actions.yml").getString("actions.package"), "Package qualified math placeholder should be replaced with a function call");
        assertEquals("f(a) = 3+2", loadFile("generated_functions.yml").getString("functions.math_1"), "Generated function should contain the migrated expression");
    }

    @Test
    void new_functions_are_stored_separately_from_package_functions() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  single: 'notify %math.calc:point.reputation.amount*2%'
                """);
        final YamlConfiguration packageConfig = new YamlConfiguration();
        packageConfig.set("functions.existing", "f(a) = a");
        final File packageFile = questDirectory.resolve("package.yml").toFile();
        packageConfig.save(packageFile);
        final File actionsFile = questDirectory.resolve("actions.yml").toFile();
        original.save(actionsFile);
        final Quest quest = new Quest(logger, new DefaultConfigAccessorFactory(loggerFactory, logger), "test",
                questDirectory.toFile(), List.of(packageFile, actionsFile));
        new MathToFunction().migrate(quest);
        quest.saveAll();
        assertEquals(Map.of("existing", "f(a) = a"), loadPackageFile().getConfigurationSection("functions").getValues(false),
                "Existing package functions should stay in the package file");
        assertEquals(Map.of("math_1", "f(a) = a*2"), loadFile("generated_functions.yml").getConfigurationSection("functions").getValues(false),
                "New functions should be written to the generated file");
    }

    @Test
    void functions_are_added_to_an_existing_generated_file() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  single: 'notify %math.calc:point.reputation.amount*2%'
                """);
        final File packageFile = questDirectory.resolve("package.yml").toFile();
        new YamlConfiguration().save(packageFile);
        final File actionsFile = questDirectory.resolve("actions.yml").toFile();
        original.save(actionsFile);
        final YamlConfiguration generatedConfig = new YamlConfiguration();
        generatedConfig.set("functions.existing", "f(a) = a");
        generatedConfig.set("custom", "preserved");
        final File generatedFile = questDirectory.resolve("generated_functions.yml").toFile();
        generatedConfig.save(generatedFile);
        final Quest quest = new Quest(logger, new DefaultConfigAccessorFactory(loggerFactory, logger), "test",
                questDirectory.toFile(), List.of(packageFile, actionsFile, generatedFile));

        new MathToFunction().migrate(quest);
        quest.saveAll();

        final YamlConfiguration result = loadFile("generated_functions.yml");
        assertEquals(Map.of("existing", "f(a) = a", "math_1", "f(a) = a*2"),
                result.getConfigurationSection("functions").getValues(false), "Existing generated functions should be preserved");
        assertEquals("preserved", result.getString("custom"), "Other generated file entries should be preserved");
    }

    @Test
    void invalid_math_expression_aborts_migration() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  invalid: 'notify %math.calc:2**3%'
                """);
        final Quest quest = setupQuest("actions.yml");
        final MathToFunction migration = new MathToFunction();
        assertThrows(InvalidConfigurationException.class, () -> migration.migrate(quest), "Invalid expressions should not be lost silently");
    }

    @Test
    void quest_without_math_is_not_changed() throws InvalidConfigurationException, IOException {
        original.loadFromString("""
                actions:
                  other: 'notify %point.reputation.amount%'
                """);
        final Quest quest = setupQuest("actions.yml");
        new MathToFunction().migrate(quest);
        assertFalse(quest.getQuestConfig().contains("functions"), "No functions section should be created");
        assertFalse(questDirectory.resolve("generated_functions.yml").toFile().exists(), "No generated file should be created");
    }

    private void checkMigratedConfig(final Quest quest) throws InvalidConfigurationException {
        assertConfigContains(expected, quest.getQuestConfig(), "Expected", false);
        assertConfigContains(quest.getQuestConfig(), expected, "Quest", false);
    }

    private void checkGeneratedFunctionsFile() throws IOException, InvalidConfigurationException {
        final YamlConfiguration generatedFunctions = loadFile("generated_functions.yml");
        assertEquals(Map.of(
                        "math_2", "f(a) = 100*(15-a)",
                        "math_3", "f(a,b) = round(a/b*100,2)",
                        "math_4", "f(a) = 3+2",
                        "math_5", "f(a) = 64%32",
                        "math_6", "f(a) = a*2",
                        "math_7", "f(a) = 5+a",
                        "math_8", "f(a) = -a"),
                generatedFunctions.getConfigurationSection("functions").getValues(false),
                "All converted functions should be in the generated file");
        assertTrue(loadFile("actions.yml").contains("functions.math_1"),
                "Existing function definitions should stay in their original file");
    }
}
