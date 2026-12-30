package org.betonquest.betonquest.server.testing;

import org.betonquest.betonquest.server.testing.runner.ServerRunReport;
import org.betonquest.betonquest.server.testing.runner.ServerTestResult;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.TestAbortedException;

import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(PaperServerExtension.class)
class PaperServerRunnerIT {

    private static void verify(final ServerTestResult result) {
        final String details = Objects.requireNonNullElse(result.failure(), "");
        switch (result.status()) {
            case SUCCESSFUL -> {
            }
            case FAILED -> throw new AssertionFailedError(result.displayName() + " failed on Paper:\n" + details);
            case ABORTED, SKIPPED -> throw new TestAbortedException(result.displayName() + " was "
                    + result.status().name().toLowerCase(Locale.ROOT) + " on Paper: " + details);
        }
    }

    @TestFactory
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    Stream<DynamicTest> paper_server_tests(final ServerRunReport report) {
        assertTrue(report.betonQuestEnabled(), "BetonQuest was not enabled on Paper " + report.minecraftVersion());
        assertFalse(report.tests().isEmpty(), "Paper did not discover any server-side tests");
        assertTrue(report.tests().stream()
                        .anyMatch(result -> result.status() != ServerTestResult.Status.SKIPPED
                                && result.status() != ServerTestResult.Status.ABORTED),
                "Paper did not execute any server-side tests");
        return report.tests().stream()
                .map(result -> DynamicTest.dynamicTest(result.displayName(), () -> verify(result)));
    }
}
