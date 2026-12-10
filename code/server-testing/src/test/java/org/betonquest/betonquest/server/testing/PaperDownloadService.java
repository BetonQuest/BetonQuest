package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonArray;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Downloads and validates a stable Paper server artifact.
 */
public final class PaperDownloadService {

    /**
     * HTTP success status required from the Paper downloads service.
     */
    private static final int HTTP_OK = HttpURLConnection.HTTP_OK;

    /**
     * User-Agent for Paper downloads-service requests.
     */
    private static final String USER_AGENT = "BetonQuest-Paper-IT/1.0 (https://github.com/BetonQuest/BetonQuest)";

    /**
     * Paper release channel accepted by the integration test runner.
     */
    private static final String STABLE_CHANNEL = "STABLE";

    /**
     * Special Minecraft version value resolved to the newest stable Paper release.
     */
    private static final String NEWEST_VERSION = "newest";

    /**
     * Validates the configured Minecraft release string.
     */
    private static final Pattern VERSION_PATTERN = Pattern.compile("\\d+\\.\\d+(?:\\.\\d+)?");

    /**
     * Validates the checksum returned by the Paper downloads service.
     */
    private static final Pattern CHECKSUM_PATTERN = Pattern.compile("[0-9a-fA-F]{64}");

    private PaperDownloadService() {
    }

    /**
     * Downloads the configured stable Paper build and verifies its SHA-256 checksum.
     */
    public static Path download(final Path directory) throws IOException, NoSuchAlgorithmException {
        final String configuredVersion = PaperServerSettings.property("paper.it.minecraft-version", "1.18.2");
        final JsonObject build;
        if (NEWEST_VERSION.equals(configuredVersion)) {
            build = latestStableBuild();
        } else {
            if (!VERSION_PATTERN.matcher(configuredVersion).matches()) {
                throw new IllegalArgumentException("paper.it.minecraft-version is not a valid Minecraft version");
            }
            final String requestedBuild = PaperServerSettings.property("paper.it.build", "");
            build = selectBuild(loadBuilds(configuredVersion), requestedBuild);
        }
        final JsonObject download = build.getAsJsonObject("downloads").getAsJsonObject("server:default");
        final String fileName = download.get("name").getAsString();
        final URI downloadUri = URI.create(download.get("url").getAsString());
        final String checksum = download.getAsJsonObject("checksums").get("sha256").getAsString();
        validateDownload(fileName, downloadUri, checksum);

        final Path temporaryJar = Files.createTempFile(directory, "paper-", ".download");
        final Path jar = directory.resolve(fileName);
        try {
            downloadJar(downloadUri, temporaryJar);
            if (!sha256(temporaryJar).equalsIgnoreCase(checksum)) {
                throw new IOException("Paper server download did not match its published SHA-256 checksum");
            }
            Files.move(temporaryJar, jar, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryJar);
        }
        return jar;
    }

    private static JsonObject latestStableBuild() throws IOException {
        for (final String version : PaperProjectVersions.newestFirstVersions(PaperProjectVersions.loadProject())) {
            final JsonArray builds = loadBuilds(version);
            if (hasStableBuild(builds)) {
                return selectBuild(builds, "");
            }
        }
        throw new IOException("Paper has no stable build for any Minecraft version");
    }

    private static boolean hasStableBuild(final JsonArray builds) {
        for (final JsonElement element : builds) {
            if (STABLE_CHANNEL.equals(element.getAsJsonObject().get("channel").getAsString())) {
                return true;
            }
        }
        return false;
    }

    private static JsonArray loadBuilds(final String minecraftVersion) throws IOException {
        final URI uri = URI.create("https://fill.papermc.io/v3/projects/paper/versions/" + minecraftVersion + "/builds");
        final HttpURLConnection connection = openConnection(uri, Duration.ofSeconds(30));
        try {
            if (connection.getResponseCode() != HTTP_OK) {
                throw new IOException("Paper downloads API returned HTTP " + connection.getResponseCode());
            }
            try (InputStream input = connection.getInputStream();
                 Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                final JsonElement response = JsonParser.parseReader(reader);
                if (!response.isJsonArray()) {
                    throw new IOException("Paper downloads API did not return a build list");
                }
                return response.getAsJsonArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    private static JsonObject selectBuild(final JsonArray builds, final String requestedBuild) throws IOException {
        for (final JsonElement element : builds) {
            final JsonObject build = element.getAsJsonObject();
            if (STABLE_CHANNEL.equals(build.get("channel").getAsString())
                    && (requestedBuild.isBlank() || Integer.toString(build.get("id").getAsInt()).equals(requestedBuild))) {
                return build;
            }
        }
        if (requestedBuild.isBlank()) {
            throw new IOException("Paper has no stable build for the configured Minecraft version");
        }
        throw new IOException("The configured Paper build is not a stable build for the selected Minecraft version");
    }

    private static void validateDownload(final String fileName, final URI downloadUri, final String checksum)
            throws IOException {
        if (!Path.of(fileName).getFileName().toString().equals(fileName)
                || !"https".equals(downloadUri.getScheme()) || !CHECKSUM_PATTERN.matcher(checksum).matches()) {
            throw new IOException("Paper downloads API returned invalid artifact metadata");
        }
    }

    private static void downloadJar(final URI downloadUri, final Path destination) throws IOException {
        final HttpURLConnection connection = openConnection(downloadUri, Duration.ofMinutes(5));
        try {
            if (connection.getResponseCode() != HTTP_OK) {
                throw new IOException("Paper server download returned HTTP " + connection.getResponseCode());
            }
            try (InputStream input = connection.getInputStream()) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openConnection(final URI uri, final Duration timeout) throws IOException {
        final HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setConnectTimeout(Math.toIntExact(Duration.ofSeconds(20).toMillis()));
        connection.setReadTimeout(Math.toIntExact(timeout.toMillis()));
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private static String sha256(final Path path) throws IOException, NoSuchAlgorithmException {
        final MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = Files.newInputStream(path)) {
            final byte[] buffer = new byte[8192];
            int read = input.read(buffer);
            while (read != -1) {
                digest.update(buffer, 0, read);
                read = input.read(buffer);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

}
