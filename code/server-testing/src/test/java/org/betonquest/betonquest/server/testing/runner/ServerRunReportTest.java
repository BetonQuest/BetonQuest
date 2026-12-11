package org.betonquest.betonquest.server.testing.runner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServerRunReportTest {

    @Test
    void report_survives_json_round_trip() {
        final ServerRunReport report = new ServerRunReport(true, "1.21.4", List.of(
                new ServerTestResult("[engine:junit-jupiter]/[method:a()]", "Tests > a()",
                        ServerTestResult.Status.SUCCESSFUL, null),
                new ServerTestResult("[engine:junit-jupiter]/[method:b()]", "Tests > b()",
                        ServerTestResult.Status.SKIPPED, "disabled")));

        assertEquals(report, ServerRunReport.fromJson(report.toJson()), "Report should be unchanged after round trip");
    }

    @Test
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    void failed_result_contains_stack_trace() {
        final ServerTestResult result = ServerTestResult.failed("id", "Tests > c()", new IllegalStateException("boom"));
        final ServerRunReport parsed = ServerRunReport.fromJson(
                new ServerRunReport(true, "1.18.2", List.of(result)).toJson());

        final ServerTestResult parsedResult = parsed.tests().get(0);
        assertEquals(ServerTestResult.Status.FAILED, parsedResult.status(), "Status should be failed");
        final String failure = parsedResult.failure();
        assertNotNull(failure, "Failure should be present");
        assertTrue(failure.contains("IllegalStateException: boom"), "Failure should contain the exception");
        assertTrue(failure.contains("ServerRunReportTest"), "Failure should contain the stack trace");
    }

    @Test
    void report_of_disabled_betonquest_is_read() {
        final ServerRunReport parsed = ServerRunReport.fromJson(
                "{\"betonQuestEnabled\":false,\"minecraftVersion\":\"1.20.6\",\"tests\":[]}");

        assertFalse(parsed.betonQuestEnabled(), "BetonQuest should be reported as disabled");
        assertTrue(parsed.tests().isEmpty(), "No tests should be reported");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "[]",
            "not json {",
            "{\"minecraftVersion\":\"1.20.6\",\"tests\":[]}",
            "{\"betonQuestEnabled\":true,\"minecraftVersion\":\"1.20.6\",\"tests\":{}}",
            "{\"betonQuestEnabled\":true,\"minecraftVersion\":\"1.20.6\",\"tests\":[1]}",
            "{\"betonQuestEnabled\":true,\"minecraftVersion\":\"1.20.6\",\"tests\":[{\"id\":\"a\"}]}",
            "{\"betonQuestEnabled\":true,\"minecraftVersion\":\"1.20.6\",\"tests\":"
                    + "[{\"id\":\"a\",\"displayName\":\"a\",\"status\":\"UNKNOWN\"}]}"
    })
    void invalid_report_is_rejected(final String json) {
        assertThrows(IllegalArgumentException.class, () -> ServerRunReport.fromJson(json),
                "Invalid report should be rejected");
    }
}
