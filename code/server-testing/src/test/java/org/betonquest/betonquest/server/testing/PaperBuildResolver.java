package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Selects stable Paper builds from the Fill v3 API.
 */
public final class PaperBuildResolver {

    /**
     * Special Minecraft version value resolved to the newest stable Paper release.
     */
    public static final String NEWEST_VERSION = "newest";

    /**
     * Base URI of the Paper project in the Fill v3 API.
     */
    private static final String PROJECT_URI = "https://fill.papermc.io/v3/projects/paper";

    /**
     * Paper release channel accepted by the integration test runner.
     */
    private static final String STABLE_CHANNEL = "STABLE";

    /**
     * Validates Minecraft release strings.
     */
    private static final Pattern VERSION_PATTERN = Pattern.compile("\\d+\\.\\d+(?:\\.\\d+)?");

    /**
     * Validates SHA-256 checksums.
     */
    private static final Pattern CHECKSUM_PATTERN = Pattern.compile("[0-9a-fA-F]{64}");

    /**
     * Transport used to access the Paper downloads service.
     */
    private final PaperDownloader.Transport transport;

    /**
     * Creates a build resolver.
     *
     * @param transport the transport used to access the Paper downloads service
     */
    public PaperBuildResolver(final PaperDownloader.Transport transport) {
        this.transport = transport;
    }

    private static void addStableVersions(final List<String> versions, final JsonElement group) throws IOException {
        if (!group.isJsonArray()) {
            throw new IOException("Paper downloads API returned an invalid version group");
        }
        for (final JsonElement version : group.getAsJsonArray()) {
            if (version.isJsonPrimitive() && VERSION_PATTERN.matcher(version.getAsString()).matches()) {
                versions.add(version.getAsString());
            }
        }
    }

    private static boolean hasStableBuild(final JsonArray builds) {
        for (final JsonElement build : builds) {
            if (isStable(build)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isStable(final JsonElement build) {
        return STABLE_CHANNEL.equals(build.getAsJsonObject().get("channel").getAsString());
    }

    private static JsonObject selectBuild(final JsonArray builds, final String requestedBuild) throws IOException {
        for (final JsonElement element : builds) {
            final JsonObject build = element.getAsJsonObject();
            if (isStable(build)
                    && (requestedBuild.isBlank() || Integer.toString(build.get("id").getAsInt()).equals(requestedBuild))) {
                return build;
            }
        }
        if (requestedBuild.isBlank()) {
            throw new IOException("Paper has no stable build for the configured Minecraft version");
        }
        throw new IOException("Paper build " + requestedBuild + " is not a stable build for the selected version");
    }

    private static PaperArtifact artifact(final JsonObject build) throws IOException {
        final JsonObject download = build.getAsJsonObject("downloads").getAsJsonObject("server:default");
        final String fileName = download.get("name").getAsString();
        final URI uri = URI.create(download.get("url").getAsString());
        final String checksum = download.getAsJsonObject("checksums").get("sha256").getAsString();
        if (!Path.of(fileName).getFileName().toString().equals(fileName)
                || !"https".equals(uri.getScheme()) || !CHECKSUM_PATTERN.matcher(checksum).matches()) {
            throw new IOException("Paper downloads API returned invalid artifact metadata");
        }
        return new PaperArtifact(fileName, uri, checksum);
    }

    /**
     * Resolves the server artifact of a stable build.
     *
     * @param minecraftVersion the Minecraft version or {@link #NEWEST_VERSION}
     * @param build            the build number or an empty string for the latest stable build
     * @return the server artifact
     * @throws IOException if no matching stable build exists or the metadata is invalid
     */
    public PaperArtifact resolve(final String minecraftVersion, final String build) throws IOException {
        if (NEWEST_VERSION.equals(minecraftVersion)) {
            for (final String version : newestFirstVersions()) {
                final JsonArray builds = loadBuilds(version);
                if (hasStableBuild(builds)) {
                    return artifact(selectBuild(builds, ""));
                }
            }
            throw new IOException("Paper has no stable build for any Minecraft version");
        }
        if (!VERSION_PATTERN.matcher(minecraftVersion).matches()) {
            throw new IllegalArgumentException("'" + minecraftVersion + "' is not a valid Minecraft version");
        }
        return artifact(selectBuild(loadBuilds(minecraftVersion), build));
    }

    private List<String> newestFirstVersions() throws IOException {
        final JsonElement project = transport.fetchJson(URI.create(PROJECT_URI));
        final JsonElement versions = project.isJsonObject() ? project.getAsJsonObject().get("versions") : null;
        if (versions == null || !versions.isJsonObject()) {
            throw new IOException("Paper downloads API did not return project versions");
        }
        final List<String> result = new ArrayList<>();
        for (final Map.Entry<String, JsonElement> group : versions.getAsJsonObject().entrySet()) {
            addStableVersions(result, group.getValue());
        }
        return result;
    }

    private JsonArray loadBuilds(final String minecraftVersion) throws IOException {
        final JsonElement response = transport.fetchJson(
                URI.create(PROJECT_URI + "/versions/" + minecraftVersion + "/builds"));
        if (!response.isJsonArray()) {
            throw new IOException("Paper downloads API did not return a build list");
        }
        return response.getAsJsonArray();
    }

    /**
     * Server jar described by the Paper downloads service.
     *
     * @param fileName the file name of the jar
     * @param uri      the download location
     * @param sha256   the expected SHA-256 checksum
     */
    public record PaperArtifact(String fileName, URI uri, String sha256) {

    }
}
