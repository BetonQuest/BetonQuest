package org.betonquest.betonquest.server.testing;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Sends authenticated Minecraft RCON packets to a Paper test server. */
public final class RconClient implements AutoCloseable {

    /** Upper limit for one RCON response packet. */
    private static final int MAX_PACKET_SIZE = 1_048_576;

    /** Socket used for the authenticated RCON connection. */
    private final Socket socket;

    /** Input stream for little-endian RCON packets. */
    private final DataInputStream input;

    /** Output stream for little-endian RCON packets. */
    private final DataOutputStream output;

    /** Opens an RCON connection with the default command timeout. */
    public RconClient(final Endpoint endpoint) throws IOException {
        this(endpoint, 5_000);
    }

    /** Opens an RCON connection with a configured response timeout. */
    public RconClient(final Endpoint endpoint, final int readTimeoutMillis) throws IOException {
        socket = new Socket();
        final Packet response;
        try {
            socket.connect(new InetSocketAddress(endpoint.host(), endpoint.port()), 3_000);
            socket.setSoTimeout(readTimeoutMillis);
            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
            writePacket(1, 3, endpoint.password());
            response = readPacket();
        } catch (final IOException exception) {
            try {
                socket.close();
            } catch (final IOException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
        if (response.requestId() == -1 || response.requestId() != 1 || response.type() != 2) {
            socket.close();
            throw new IOException("Paper RCON authentication failed");
        }
    }

    /** Executes a server command and returns its response text. */
    public String execute(final String command) throws IOException {
        writePacket(2, 2, command);
        for (int attempt = 0; attempt < 5; attempt++) {
            final Packet response = readPacket();
            if (response.requestId() == 2 && response.type() == 0) {
                return response.body();
            }
        }
        throw new IOException("Paper RCON did not return a command response");
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }

    private void writePacket(final int requestId, final int type, final String body) throws IOException {
        final byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        final int packetLength = Integer.BYTES * 2 + bodyBytes.length + 2;
        output.writeInt(Integer.reverseBytes(packetLength));
        output.writeInt(Integer.reverseBytes(requestId));
        output.writeInt(Integer.reverseBytes(type));
        output.write(bodyBytes);
        output.writeByte(0);
        output.writeByte(0);
        output.flush();
    }

    private Packet readPacket() throws IOException {
        final int packetLength;
        try {
            packetLength = Integer.reverseBytes(input.readInt());
        } catch (final EOFException exception) {
            throw new IOException("Paper RCON closed the connection unexpectedly", exception);
        }
        if (packetLength < Integer.BYTES * 2 + 2 || packetLength > MAX_PACKET_SIZE) {
            throw new IOException("Paper RCON returned an invalid packet length");
        }
        final byte[] packet = new byte[packetLength];
        input.readFully(packet);
        final ByteBuffer buffer = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
        final int requestId = buffer.getInt();
        final int type = buffer.getInt();
        final byte[] body = new byte[packetLength - Integer.BYTES * 2 - 2];
        buffer.get(body);
        return new Packet(requestId, type, new String(body, StandardCharsets.UTF_8));
    }

    /** Connection parameters for a Paper RCON endpoint.
     *
     * @param host RCON host name
     * @param port RCON port
     * @param password RCON password
     */
    public record Endpoint(String host, int port, String password) {

        /** Validates the endpoint values. */
        public Endpoint {
            Objects.requireNonNull(host);
            Objects.requireNonNull(password);
            if (host.isBlank() || password.isBlank() || port < 1 || port > 65_535) {
                throw new IllegalArgumentException("Invalid Paper RCON endpoint");
            }
        }
    }

    private record Packet(int requestId, int type, String body) {
    }
}