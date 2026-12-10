package org.betonquest.betonquest.server.testing;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class PaperServerRunnerIT {

    /**
     * Matches the result contract emitted by the Paper-side JUnit runner.
     */
    private static final Pattern RESULT_PATTERN = Pattern.compile(
            "PAPER_IT_RESULT status=(passed|failed) found=(\\d+) succeeded=(\\d+) failed=(\\d+) skipped=(\\d+)");

    private static TestResult parseResult(final String response) {
        final Matcher result = RESULT_PATTERN.matcher(response);
        if (!result.find()) {
            throw new IllegalArgumentException("Paper did not return a structured test result: " + response);
        }
        return new TestResult(result.group(1), Integer.parseInt(result.group(2)), Integer.parseInt(result.group(3)),
                Integer.parseInt(result.group(4)), Integer.parseInt(result.group(5)));
    }

    @Test
    void paper_server_reports_all_expected_tests_as_successful() throws IOException, InterruptedException {
        final Duration timeout = Duration.ofSeconds(Long.parseLong(
                System.getProperty("paper.it.timeout-seconds", "180")));
        final String response = PaperServerController.awaitLocalResult(timeout);
        PaperServerController.awaitLocalShutdown(timeout);
        final int expectedTests = Integer.parseInt(System.getProperty("paper.it.expected-tests", "2"));
        assertEquals(new TestResult("passed", expectedTests, expectedTests, 0, 0), parseResult(response), response);
    }

    private record TestResult(String status, int found, int succeeded, int failed, int skipped) {

    }
}
