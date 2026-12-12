package org.betonquest.betonquest.testing;

import org.apache.commons.io.FileUtils;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

/**
 * Testing source that uses bundled files from the jar.
 */
public final class BundledTestingSource {

    /**
     * Path to the root folder of the test package.
     */
    private static final String PACKAGE_ROOT = "QuestPackages/bqTesting";

    /**
     * Paths to the files inside the test package.
     */
    private static final String[] PATHS = {
            "/package.yml"
    };

    /**
     * Private constructor to prevent instantiation.
     */
    private BundledTestingSource() {
    }

    /**
     * Updates the test package by clearing and copying it.
     *
     * @param plugin the plugin to use
     * @throws IOException if an error occurs while updating the test package
     */
    public static void updateTestPackage(final Plugin plugin) throws IOException {
        final File packageFolder = new File(plugin.getDataFolder(), PACKAGE_ROOT);
        FileUtils.deleteDirectory(packageFolder);
        for (final String path : PATHS) {
            plugin.saveResource(PACKAGE_ROOT + path, true);
        }
    }
}
