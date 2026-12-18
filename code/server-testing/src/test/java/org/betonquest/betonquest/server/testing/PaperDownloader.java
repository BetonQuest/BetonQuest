package org.betonquest.betonquest.server.testing;

import com.google.gson.JsonElement;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Downloads stable Paper server jars and caches them, verified by their SHA-256 checksum.
 */
public final class PaperDownloader {

    /**
     * Transport used to access the Paper downloads service.
     */
    private final Transport transport;

    /**
     * Resolver selecting the build to download.
     */
    private final PaperBuildResolver buildResolver;

    /**
     * Directory the downloaded server jars are cached in.
     */
    private final Path cacheDirectory;

    /**
     * Creates a downloader.
     *
     * @param transport      the transport used to access the Paper downloads service
     * @param cacheDirectory the directory the server jars are cached in
     */
    public PaperDownloader(final Transport transport, final Path cacheDirectory) {
        this.transport = transport;
        this.buildResolver = new PaperBuildResolver(transport);
        this.cacheDirectory = cacheDirectory;
    }

    private static String sha256(final Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path)) {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] buffer = new byte[8192];
            int read = input.read(buffer);
            while (read != -1) {
                digest.update(buffer, 0, read);
                read = input.read(buffer);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (final NoSuchAlgorithmException exception) {
            throw new IOException("SHA-256 is not supported by this JVM", exception);
        }
    }

    /**
     * Returns the cached server jar of the requested build, downloading it when it is missing or invalid.
     *
     * @param minecraftVersion the Minecraft version or {@link PaperBuildResolver#NEWEST_VERSION}
     * @param build            the build number or an empty string for the latest stable build
     * @return the verified server jar
     * @throws IOException if no matching build exists or the download fails
     */
    public Path resolve(final String minecraftVersion, final String build) throws IOException {
        final PaperBuildResolver.PaperArtifact artifact = buildResolver.resolve(minecraftVersion, build);
        Files.createDirectories(cacheDirectory);
        final Path jar = cacheDirectory.resolve(artifact.fileName());
        if (Files.isRegularFile(jar) && sha256(jar).equalsIgnoreCase(artifact.sha256())) {
            return jar;
        }
        final Path temporary = Files.createTempFile(cacheDirectory, "paper-", ".download");
        try {
            transport.download(artifact.uri(), temporary);
            if (!sha256(temporary).equalsIgnoreCase(artifact.sha256())) {
                throw new IOException("Paper server download did not match its published SHA-256 checksum");
            }
            Files.move(temporary, jar, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
        return jar;
    }

    /**
     * Access to the Paper downloads service.
     */
    public interface Transport {

        /**
         * Fetches and parses a JSON document.
         *
         * @param uri the document to fetch
         * @return the parsed JSON
         * @throws IOException if the request fails
         */
        JsonElement fetchJson(URI uri) throws IOException;

        /**
         * Downloads a file.
         *
         * @param uri         the file to download
         * @param destination the file to write to
         * @throws IOException if the download fails
         */
        void download(URI uri, Path destination) throws IOException;
    }
}
