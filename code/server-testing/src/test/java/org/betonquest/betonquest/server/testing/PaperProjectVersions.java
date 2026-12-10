package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Reads available stable Minecraft versions from Paper project metadata.
 */
public final class PaperProjectVersions {

    /**
     * HTTP success status required from the Paper downloads service.
     */
    private static final int HTTP_OK = HttpURLConnection.HTTP_OK;

    /**
     * User-Agent for Paper downloads-service requests.
     */
    private static final String USER_AGENT = "BetonQuest-Paper-IT/1.0 (https://github.com/BetonQuest/BetonQuest)";

    /**
     * Validates stable Minecraft release strings.
     */
    private static final Pattern VERSION_PATTERN = Pattern.compile("\\d+\\.\\d+(?:\\.\\d+)?");

    private PaperProjectVersions() {
    }

    /**
     * Loads the Paper project metadata.
     */
    public static JsonObject loadProject() throws IOException {
        final URI uri = URI.create("https://fill.papermc.io/v3/projects/paper");
        final HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setConnectTimeout(Math.toIntExact(Duration.ofSeconds(20).toMillis()));
        connection.setReadTimeout(Math.toIntExact(Duration.ofSeconds(30).toMillis()));
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        try {
            if (connection.getResponseCode() != HTTP_OK) {
                throw new IOException("Paper downloads API returned HTTP " + connection.getResponseCode());
            }
            try (InputStream input = connection.getInputStream();
                 Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                final JsonElement response = JsonParser.parseReader(reader);
                if (!response.isJsonObject()) {
                    throw new IOException("Paper downloads API did not return project metadata");
                }
                return response.getAsJsonObject();
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Returns stable Minecraft releases in the order supplied by Paper, newest first.
     */
    public static List<String> newestFirstVersions(final JsonObject project) throws IOException {
        final JsonElement versionsElement = project.get("versions");
        if (versionsElement == null || !versionsElement.isJsonObject()) {
            throw new IOException("Paper downloads API did not return project versions");
        }
        final List<String> versions = new ArrayList<>();
        for (final Map.Entry<String, JsonElement> versionGroup : versionsElement.getAsJsonObject().entrySet()) {
            addStableVersions(versions, versionGroup.getValue());
        }
        return versions;
    }

    private static void addStableVersions(final List<String> versions, final JsonElement versionGroup)
            throws IOException {
        if (!versionGroup.isJsonArray()) {
            throw new IOException("Paper downloads API returned an invalid version group");
        }
        for (final JsonElement version : versionGroup.getAsJsonArray()) {
            if (isStableVersion(version)) {
                versions.add(version.getAsString());
            }
        }
    }

    private static boolean isStableVersion(final JsonElement version) {
        return version.isJsonPrimitive() && version.getAsJsonPrimitive().isString()
                && VERSION_PATTERN.matcher(version.getAsString()).matches();
    }
}