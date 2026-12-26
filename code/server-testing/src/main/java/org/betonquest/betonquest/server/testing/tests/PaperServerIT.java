package org.betonquest.betonquest.server.testing.tests;

import org.betonquest.betonquest.server.testing.runner.ServerTestExtension;
import org.betonquest.betonquest.server.testing.runner.ServerThread;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ServerTestExtension.class)
class PaperServerIT {

    @Test
    void tests_run_beside_the_main_thread_and_can_call_into_it(final ServerThread server) throws Exception {
        assertFalse(Bukkit.isPrimaryThread(), "Server-side tests must not block Paper's main thread");
        assertTrue(server.call(Bukkit::isPrimaryThread), "Calls must be executed on Paper's main thread");
    }

    @Test
    void server_keeps_ticking_while_tests_run(final ServerThread server) throws Exception {
        final int before = server.call(Bukkit::getCurrentTick);
        server.awaitTicks(5);
        assertTrue(server.call(Bukkit::getCurrentTick) >= before + 5, "Paper must process ticks during tests");
    }

    @Test
    void betonquest_plugin_is_enabled() {
        final Plugin betonQuest = Bukkit.getPluginManager().getPlugin("BetonQuest");
        assertNotNull(betonQuest, "BetonQuest must be loaded before the server-side suite starts");
        assertTrue(betonQuest.isEnabled(), "BetonQuest must be enabled before the server-side suite starts");
    }
}
