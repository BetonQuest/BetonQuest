package org.betonquest.betonquest.server.testing.runner;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Report of a complete server-side test run, exchanged between the Paper plugin and Maven Failsafe.
 *
 * @param betonQuestEnabled if BetonQuest was enabled when the run started
 * @param minecraftVersion  the Minecraft version of the server
 * @param tests             the results of all executed server-side tests
 */
public record ServerRunReport(boolean betonQuestEnabled, String minecraftVersion, List<ServerTestResult> tests) {

    /**
     * Name of the report file inside the plugin's data folder.
     */
    public static final String FILE_NAME = "result.json";

    /**
     * Creates a report with an immutable copy of the test results.
     *
     * @param betonQuestEnabled if BetonQuest was enabled when the run started
     * @param minecraftVersion  the Minecraft version of the server
     * @param tests             the results of all executed server-side tests
     */
    public ServerRunReport {
        tests = List.copyOf(tests);
    }

    /**
     * Reads a report from its JSON representation.
     *
     * @param json the JSON text
     * @return the parsed report
     * @throws IllegalArgumentException if the text does not describe a valid report
     */
    public static ServerRunReport fromJson(final String json) {
        try {
            final JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("Server run report is not a JSON object");
            }
            final JsonObject report = element.getAsJsonObject();
            return new ServerRunReport(required(report, "betonQuestEnabled").getAsBoolean(),
                    required(report, "minecraftVersion").getAsString(), parseTests(required(report, "tests")));
        } catch (final JsonParseException | IllegalStateException | UnsupportedOperationException exception) {
            throw new IllegalArgumentException("Server run report is not valid JSON", exception);
        }
    }

    private static JsonElement required(final JsonObject report, final String key) {
        final JsonElement element = report.get(key);
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("Server run report is missing '" + key + "'");
        }
        return element;
    }

    private static List<ServerTestResult> parseTests(final JsonElement tests) {
        if (!tests.isJsonArray()) {
            throw new IllegalArgumentException("Server run report does not contain a test list");
        }
        final List<ServerTestResult> results = new ArrayList<>();
        for (final JsonElement test : tests.getAsJsonArray()) {
            if (!test.isJsonObject()) {
                throw new IllegalArgumentException("Server run report contains an invalid test result");
            }
            results.add(ServerTestResult.fromJson(test.getAsJsonObject()));
        }
        return results;
    }

    /**
     * Converts this report to formatted JSON.
     *
     * @return the JSON text
     */
    public String toJson() {
        final JsonObject json = new JsonObject();
        json.addProperty("betonQuestEnabled", betonQuestEnabled);
        json.addProperty("minecraftVersion", minecraftVersion);
        final JsonArray array = new JsonArray();
        tests.forEach(test -> array.add(test.toJson()));
        json.add("tests", array);
        return new GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(json);
    }
}
