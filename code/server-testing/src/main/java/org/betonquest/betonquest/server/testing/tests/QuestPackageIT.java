package org.betonquest.betonquest.server.testing.tests;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.server.testing.runner.ServerTestExtension;
import org.betonquest.betonquest.server.testing.runner.ServerThread;
import org.bukkit.Bukkit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ServerTestExtension.class)
class QuestPackageIT {

    /**
     * Name of the fixture package copied into the server before the start.
     */
    private static final String PACKAGE = "server-testing";

    private static boolean test(final BetonQuestApi api, final String condition) throws QuestException {
        final ConditionIdentifier identifier = api.identifiers().getFactory(ConditionIdentifier.class)
                .parseIdentifier(null, PACKAGE + ">" + condition);
        return api.conditions().manager().test(null, identifier);
    }

    @Test
    void fixture_package_is_loaded(final ServerThread server, final BetonQuestApi api) throws Exception {
        assertNotNull(server.call(() -> api.packages().getPackage(PACKAGE)), "Fixture package must be loaded");
    }

    @Test
    void fixture_conditions_are_evaluated(final ServerThread server, final BetonQuestApi api) throws Exception {
        assertTrue(server.call(() -> test(api, "always_true")), "always_true must be true");
        assertFalse(server.call(() -> test(api, "always_false")), "always_false must be false");
    }

    @Test
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    void reload_command_keeps_fixture_package_working(final ServerThread server, final BetonQuestApi api)
            throws Exception {
        assertTrue(server.call(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "betonquest reload")),
                "Reload command must be handled");
        server.awaitTicks(40);
        assertNotNull(server.call(() -> api.packages().getPackage(PACKAGE)), "Fixture package must be reloaded");
        assertTrue(server.call(() -> test(api, "always_true")), "always_true must be true after reload");
    }
}
