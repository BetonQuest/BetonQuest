package org.betonquest.betonquest.server.testing.runner;

import org.jetbrains.annotations.Nullable;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Collects the result of every server-side test for the JSON run report.
 */
public final class JsonReportListener implements TestExecutionListener {

    /**
     * Collected results in execution order.
     */
    private final List<ServerTestResult> collected = new CopyOnWriteArrayList<>();

    /**
     * Currently executed test plan.
     */
    @Nullable
    private TestPlan testPlan;

    /**
     * Creates an empty report listener.
     */
    public JsonReportListener() {
    }

    @Override
    public void testPlanExecutionStarted(final TestPlan testPlan) {
        this.testPlan = testPlan;
    }

    @Override
    public void executionSkipped(final TestIdentifier testIdentifier, final String reason) {
        collected.add(new ServerTestResult(testIdentifier.getUniqueId(), displayName(testIdentifier),
                ServerTestResult.Status.SKIPPED, reason));
    }

    @Override
    public void executionFinished(final TestIdentifier testIdentifier, final TestExecutionResult testExecutionResult) {
        final TestExecutionResult.Status status = testExecutionResult.getStatus();
        if (!testIdentifier.isTest() && status == TestExecutionResult.Status.SUCCESSFUL) {
            return;
        }
        final String uniqueId = testIdentifier.getUniqueId();
        final String name = displayName(testIdentifier);
        final Optional<Throwable> throwable = testExecutionResult.getThrowable();
        final ServerTestResult result = switch (status) {
            case SUCCESSFUL -> new ServerTestResult(uniqueId, name, ServerTestResult.Status.SUCCESSFUL, null);
            case ABORTED -> new ServerTestResult(uniqueId, name, ServerTestResult.Status.ABORTED,
                    throwable.map(Throwable::getMessage).orElse(null));
            case FAILED -> throwable.map(cause -> ServerTestResult.failed(uniqueId, name, cause))
                    .orElseGet(() -> new ServerTestResult(uniqueId, name, ServerTestResult.Status.FAILED, null));
        };
        collected.add(result);
    }

    /**
     * Returns all results collected so far.
     *
     * @return an immutable copy of the collected results
     */
    public List<ServerTestResult> results() {
        return List.copyOf(collected);
    }

    private String displayName(final TestIdentifier testIdentifier) {
        if (testPlan == null) {
            return testIdentifier.getDisplayName();
        }
        return testPlan.getParent(testIdentifier)
                .filter(parent -> parent.getParentId().isPresent())
                .map(parent -> parent.getDisplayName() + " > " + testIdentifier.getDisplayName())
                .orElseGet(testIdentifier::getDisplayName);
    }
}
