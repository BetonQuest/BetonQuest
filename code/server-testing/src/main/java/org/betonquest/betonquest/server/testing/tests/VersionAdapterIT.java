package org.betonquest.betonquest.server.testing.tests;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VersionAdapterIT {

    /**
     * Version adapter classes relative to the BetonQuest base package.
     */
    private static final List<String> ADAPTERS = List.of("mc_1_20_6/BundledMC_1_20_6", "mc_1_21_4/BundledMC_1_21_4",
            "mc_1_21_8/BundledMC_1_21_8");

    private static boolean isBundled(final Plugin plugin, final String adapter) throws IOException {
        try (InputStream resource = plugin.getResource("org/betonquest/betonquest/" + adapter + ".class")) {
            return resource != null;
        }
    }

    @Test
    void all_version_adapters_are_bundled_in_the_plugin() {
        final Plugin betonQuest = Bukkit.getPluginManager().getPlugin("BetonQuest");
        assertNotNull(betonQuest, "BetonQuest must be loaded");
        assertAll(ADAPTERS.stream().map(adapter -> () -> assertTrue(isBundled(betonQuest, adapter),
                "Version adapter " + adapter + " must be bundled in the BetonQuest jar")));
    }
}
