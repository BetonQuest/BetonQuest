package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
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
import java.time.Duration;

/**
 * Accesses the Paper downloads service over HTTPS.
 */
public final class HttpTransport implements PaperDownloader.Transport {

    /**
     * User-Agent for Paper downloads-service requests.
     */
    private static final String USER_AGENT = "BetonQuest-Paper-IT/1.0 (https://github.com/BetonQuest/BetonQuest)";

    /**
     * Creates the HTTP transport.
     */
    public HttpTransport() {
    }

    @Override
    public JsonElement fetchJson(final URI uri) throws IOException {
        final HttpURLConnection connection = open(uri, Duration.ofSeconds(30));
        try (InputStream input = connection.getInputStream();
             Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        } catch (final JsonParseException exception) {
            throw new IOException("Paper downloads API returned invalid JSON for " + uri, exception);
        } finally {
            connection.disconnect();
        }
    }

    @Override
    public void download(final URI uri, final Path destination) throws IOException {
        final HttpURLConnection connection = open(uri, Duration.ofMinutes(5));
        try (InputStream input = connection.getInputStream()) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            connection.disconnect();
        }
    }

    private HttpURLConnection open(final URI uri, final Duration readTimeout) throws IOException {
        final HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setConnectTimeout(Math.toIntExact(Duration.ofSeconds(20).toMillis()));
        connection.setReadTimeout(Math.toIntExact(readTimeout.toMillis()));
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            final int status = connection.getResponseCode();
            connection.disconnect();
            throw new IOException("Paper downloads service returned HTTP " + status + " for " + uri);
        }
        return connection;
    }
}
