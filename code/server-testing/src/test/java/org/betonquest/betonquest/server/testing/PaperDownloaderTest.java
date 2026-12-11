package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaperDownloaderTest {

    private static final String CONTENT = "paper-jar";

    private static final String PROJECT = "https://fill.papermc.io/v3/projects/paper";

    @TempDir
    private Path cache;

    private PaperDownloader.Transport transport;

    private PaperDownloader downloader;

    private static JsonElement fixture(final URI uri) throws IOException {
        final String path = PROJECT.equals(uri.toString()) ? "project"
                : "builds-" + uri.getPath().replaceAll(".*/versions/([^/]+)/builds", "$1");
        try (InputStream input = Objects.requireNonNull(
                PaperDownloaderTest.class.getResourceAsStream("/fill/" + path + ".json"), path);
             Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        }
    }

    @BeforeEach
    void setUp() throws IOException {
        transport = mock(PaperDownloader.Transport.class);
        when(transport.fetchJson(any())).thenAnswer(invocation -> fixture(invocation.getArgument(0)));
        doAnswer(invocation -> Files.writeString(invocation.getArgument(1), CONTENT))
                .when(transport).download(any(), any());
        downloader = new PaperDownloader(transport, cache);
    }

    @Test
    void latest_stable_build_is_selected_without_build_number() throws IOException {
        final Path jar = downloader.resolve("1.21.4", "");

        assertEquals(cache.resolve("paper-1.21.4-232.jar"), jar, "Latest stable build should be selected");
        assertEquals(CONTENT, Files.readString(jar), "Downloaded content should be stored");
    }

    @Test
    void requested_stable_build_is_selected() throws IOException {
        assertEquals(cache.resolve("paper-1.21.4-231.jar"), downloader.resolve("1.21.4", "231"),
                "Requested build should be selected");
    }

    @Test
    void unstable_requested_build_is_rejected() {
        assertThrows(IOException.class, () -> downloader.resolve("1.21.4", "233"),
                "Unstable build should be rejected");
    }

    @Test
    void version_without_stable_build_is_rejected() {
        assertThrows(IOException.class, () -> downloader.resolve("1.21.5", ""),
                "Version without stable build should be rejected");
    }

    @Test
    void newest_resolves_to_newest_version_with_stable_build() throws IOException {
        assertEquals(cache.resolve("paper-1.21.4-232.jar"),
                downloader.resolve(PaperBuildResolver.NEWEST_VERSION, ""),
                "Newest should skip versions without stable builds");
    }

    @Test
    void invalid_version_is_rejected() {
        assertThrows(IllegalArgumentException.class, () -> downloader.resolve("1.21/../x", ""),
                "Invalid version should be rejected");
    }

    @Test
    void insecure_metadata_is_rejected() {
        assertThrows(IOException.class, () -> downloader.resolve("1.20.6", ""),
                "Insecure metadata should be rejected");
    }

    @Test
    void cached_jar_with_valid_checksum_is_reused() throws IOException {
        Files.writeString(cache.resolve("paper-1.21.4-232.jar"), CONTENT);

        downloader.resolve("1.21.4", "232");

        verify(transport, never()).download(any(), any());
    }

    @Test
    void cached_jar_with_invalid_checksum_is_downloaded_again() throws IOException {
        Files.writeString(cache.resolve("paper-1.21.4-232.jar"), "corrupt");

        final Path jar = downloader.resolve("1.21.4", "232");

        assertEquals(CONTENT, Files.readString(jar), "Corrupt cache entry should be replaced");
    }

    @Test
    void download_with_wrong_checksum_is_rejected() throws IOException {
        doAnswer(invocation -> Files.writeString(invocation.getArgument(1), "tampered"))
                .when(transport).download(any(), any());

        assertThrows(IOException.class, () -> downloader.resolve("1.21.4", "232"),
                "Download with wrong checksum should be rejected");
        assertFalse(Files.exists(cache.resolve("paper-1.21.4-232.jar")), "Rejected download should not be cached");
    }
}
