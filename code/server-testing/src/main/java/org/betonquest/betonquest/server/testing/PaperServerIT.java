package org.betonquest.betonquest.server.testing;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaperServerIT {

    @Test
    void paper_server_is_running_on_main_thread() {
        assertNotNull(Bukkit.getServer(), "Paper must expose a running server instance");
        assertTrue(Bukkit.isPrimaryThread(), "Server-side JUnit tests must execute on Paper's main thread");
    }

    @Test
    void betonquest_plugin_is_enabled() {
        final Plugin betonQuest = Bukkit.getPluginManager().getPlugin("BetonQuest");
        assertNotNull(betonQuest, "BetonQuest must be loaded before the server-side suite starts");
        assertTrue(betonQuest.isEnabled(), "BetonQuest must be enabled before the server-side suite starts");
    }
}
