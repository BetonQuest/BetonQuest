package org.betonquest.betonquest.server.testing.runner;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

/**
 * Result of a single server-side test.
 *
 * @param uniqueId    the unique JUnit identifier of the test
 * @param displayName the human-readable name of the test
 * @param status      the outcome of the test
 * @param failure     the failure description or skip reason, if any
 */
public record ServerTestResult(String uniqueId, String displayName, Status status, @Nullable String failure) {

    /**
     * Creates a failed result from a throwable.
     *
     * @param uniqueId    the unique identifier of the failed element
     * @param displayName the human-readable name of the failed element
     * @param throwable   the cause of the failure
     * @return the failed result containing the stack trace
     */
    public static ServerTestResult failed(final String uniqueId, final String displayName, final Throwable throwable) {
        final StringWriter writer = new StringWriter();
        throwable.printStackTrace(new PrintWriter(writer));
        return new ServerTestResult(uniqueId, displayName, Status.FAILED, writer.toString());
    }

    /**
     * Reads a result from its JSON representation.
     *
     * @param json the JSON object
     * @return the parsed result
     * @throws IllegalArgumentException if the JSON does not describe a valid result
     */
    public static ServerTestResult fromJson(final JsonObject json) {
        final JsonElement failure = json.get("failure");
        return new ServerTestResult(requiredString(json, "uniqueId"), requiredString(json, "displayName"),
                Status.valueOf(requiredString(json, "status").toUpperCase(Locale.ROOT)),
                failure == null || failure.isJsonNull() ? null : failure.getAsString());
    }

    private static String requiredString(final JsonObject json, final String key) {
        final JsonElement element = json.get(key);
        if (element == null || !element.isJsonPrimitive()) {
            throw new IllegalArgumentException("Server test result is missing '" + key + "'");
        }
        return element.getAsString();
    }

    /**
     * Converts this result to JSON.
     *
     * @return the JSON representation
     */
    public JsonObject toJson() {
        final JsonObject json = new JsonObject();
        json.addProperty("uniqueId", uniqueId);
        json.addProperty("displayName", displayName);
        json.addProperty("status", status.name());
        json.addProperty("failure", failure);
        return json;
    }

    /**
     * Outcome of a server-side test.
     */
    public enum Status {
        /**
         * The test passed.
         */
        SUCCESSFUL,
        /**
         * The test failed.
         */
        FAILED,
        /**
         * The test was aborted, e.g. by a failed assumption.
         */
        ABORTED,
        /**
         * The test was not executed, e.g. because it is disabled.
         */
        SKIPPED
    }
}
