package org.betonquest.betonquest.lib.config.util;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

/**
 * This is an abstract class that provides a basic test setup for tests with
 * a {@link Configuration} or {@link ConfigurationSection}.
 * It also mocks {@link World}s, {@link ItemStack}s and {@link OfflinePlayer}s.
 *
 * @param <T> a {@link ConfigurationSection} or a class implementing {@link ConfigurationSection}
 */
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class AbstractConfigBaseTest<T extends ConfigurationSection> {

    /**
     * The mocked valid {@link World} instance for testing.
     */
    protected final World world;

    /**
     * The mocked invalid {@link World} instance for testing.
     */
    protected final World worldInvalid = mock(World.class, "InvalidWorld");

    /**
     * The {@link T} instance for testing.
     */
    protected final T config;

    /**
     * Empty constructor.
     *
     * @param config The {@link T} to be tested
     */
    public AbstractConfigBaseTest(final T config) {
        this.config = config;
        final Location location = config.getLocation("location");
        if (location == null) {
            world = mock(World.class, "ValidWorld");
        } else {
            final World locationWorld = location.getWorld();
            world = locationWorld == null ? mock(World.class, "ValidWorld") : locationWorld;
        }
    }

    /**
     * Get the default {@link Configuration} for test.
     *
     * @return The {@link Configuration}
     */
    public static Configuration getDefaultConfig() {
        final Configuration config = setupConfig();
        final Configuration defaultSection = new MemoryConfiguration();
        defaultSection.set("default.key", "value");
        config.setDefaults(defaultSection);
        return config;
    }

    private static Configuration setupConfig() {
        return new ConfigurationBuilderFixture()
                .setupChildSection()
                .setupGet()
                .setupExistingSet()
                .setupString()
                .setupInteger()
                .setupBoolean()
                .setupDouble()
                .setupLong()
                .setupList()
                .setupStringList()
                .setupIntegerList()
                .setupBooleanList()
                .setupDoubleList()
                .setupCharacterList()
                .setupMapList()
                .setupObject()
                .setupVector()
                .setupColor()
                .setupSection()
                .setupLocation()
                .setupItem()
                .setupOfflinePlayer(UUID.fromString("eba17d33-959d-42a7-a4d9-e9aebef5969e"))
                .build();
    }

    /**
     * Set up the original configuration.
     *
     * @return The original configuration.
     */
    protected static Configuration setupOriginal() {
        return new ConfigurationBuilderFixture()
                .setupChildSection()
                .setupString()
                .setupDouble()
                .setupStringList()
                .setupDoubleList()
                .setupObject()
                .setupSection()
                .setupOfflinePlayer(UUID.fromString("eba17d33-959d-42a7-a4d9-e9aebef5969e"))
                .setupExistingSet()
                .build();
    }

    /**
     * Set up the fallback configuration.
     *
     * @return The fallback configuration.
     */
    protected static Configuration setupFallback() {
        return new ConfigurationBuilderFixture()
                .setupGet()
                .setupInteger()
                .setupLong()
                .setupIntegerList()
                .setupCharacterList()
                .setupVector()
                .setupLocation()
                .setupBoolean()
                .setupList()
                .setupBooleanList()
                .setupMapList()
                .setupColor()
                .setupItem()
                .build();
    }

    /**
     * Set up a part of the multi configuration.
     *
     * @return The part of the multi configuration.
     */
    protected static ConfigurationSection setupMultiConfig1() {
        return new ConfigurationBuilderFixture()
                .setupChildSection()
                .setupString()
                .setupDouble()
                .setupStringList()
                .setupDoubleList()
                .setupObject()
                .setupSection()
                .setupOfflinePlayer(UUID.fromString("eba17d33-959d-42a7-a4d9-e9aebef5969e"))
                .build();
    }

    /**
     * Set up a part of the multi configuration.
     *
     * @return The part of the multi configuration.
     */
    protected static ConfigurationSection setupMultiConfig2() {
        return new ConfigurationBuilderFixture()
                .setupGet()
                .setupInteger()
                .setupLong()
                .setupIntegerList()
                .setupCharacterList()
                .setupVector()
                .setupLocation()
                .build();
    }

    /**
     * Set up a part of the multi configuration.
     *
     * @return The part of the multi configuration.
     */
    protected static ConfigurationSection setupMultiConfig3() {
        return new ConfigurationBuilderFixture()
                .setupExistingSet()
                .setupBoolean()
                .setupList()
                .setupBooleanList()
                .setupMapList()
                .setupColor()
                .setupItem()
                .build();
    }

    /**
     * This is a {@link TestObject} for the related {@link ConfigurationSection} methods.
     *
     * @param name   The pseudo name
     * @param amount The pseudo amount
     * @param sum    The pseudo sum
     */
    public record TestObject(String name, int amount, long sum) implements ConfigurationSerializable {

        /**
         * Method to deserialize a {@link TestObject}.
         *
         * @param args The map of arguments
         * @return The created {@link TestObject}
         */
        @SuppressWarnings("unused")
        public static TestObject deserialize(final Map<String, Object> args) {
            return new TestObject((String) args.get("name"), (int) args.get("amount"), (int) args.get("sum"));
        }

        @Override
        public Map<String, Object> serialize() {
            final Map<String, Object> map = new LinkedHashMap<>();
            map.put("name", name);
            map.put("amount", amount);
            map.put("sum", sum);
            return map;
        }
    }
}
