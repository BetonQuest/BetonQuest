package org.betonquest.betonquest.server.testing;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.locks.LockSupport;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaperServerRunnerIT {

    /** Matches the result contract emitted by the Paper-side JUnit runner. */
    private static final Pattern RESULT_PATTERN = Pattern.compile(
            "PAPER_IT_RESULT status=(passed|failed) found=(\\d+) succeeded=(\\d+) failed=(\\d+) skipped=(\\d+)");

    @Test
    void paper_server_reports_all_expected_tests_as_successful() throws IOException, InterruptedException {
        final Duration timeout = Duration.ofSeconds(Long.parseLong(
                System.getProperty("paper.it.timeout-seconds", "180")));
        final String response;
        if (PaperServerSettings.LOCAL_TARGET.equals(System.getProperty("paper.it.target", "local"))) {
            response = PaperServerController.awaitLocalResult(timeout);
        } else {
            response = runExternalSuite(timeout);
        }
        final int expectedTests = Integer.parseInt(System.getProperty("paper.it.expected-tests", "2"));
        assertEquals(new TestResult("passed", expectedTests, expectedTests, 0, 0), parseResult(response), response);
    }

    private static String runExternalSuite(final Duration timeout) throws IOException, InterruptedException {
        final RconClient.Endpoint endpoint = PaperServerController.connection();
        PaperServerController.awaitReady(endpoint, timeout);
        final int timeoutMillis = Math.toIntExact(timeout.toMillis());
        final String runResponse;
        try (RconClient client = new RconClient(endpoint, timeoutMillis)) {
            runResponse = client.execute("bqserver-test ready run");
        }
        assertTrue(runResponse.contains("PAPER_IT_STATUS status=running"),
                "Paper did not acknowledge the test request: " + runResponse);

        final long deadline = System.nanoTime() + timeout.toNanos();
        String response = runResponse;
        while (!RESULT_PATTERN.matcher(response).find() && System.nanoTime() < deadline) {
            try (RconClient client = new RconClient(endpoint, timeoutMillis)) {
                response = client.execute("bqserver-test ready");
            } catch (final IOException exception) {
                LockSupport.parkNanos(Duration.ofSeconds(1).toNanos());
            }
        }
        return response;
    }

    private static TestResult parseResult(final String response) {
        final Matcher result = RESULT_PATTERN.matcher(response);
        if (!result.find()) {
            throw new IllegalArgumentException("Paper did not return a structured test result: " + response);
        }
        return new TestResult(result.group(1), Integer.parseInt(result.group(2)), Integer.parseInt(result.group(3)),
                Integer.parseInt(result.group(4)), Integer.parseInt(result.group(5)));
    }

    private record TestResult(String status, int found, int succeeded, int failed, int skipped) {
    }
}