package com.blockpilot.server.blockclock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A socket-level stand-in for the BlockClock that records each request line exactly
 * as sent (raw spaces included) and, when given a password, requires the same
 * RFC 2069 Digest login as the real device.
 */
final class FakeBlockClock implements AutoCloseable {

    private static final String REALM = "Blockclock MINI (user: admin)";
    private static final String NONCE = "afac1f248be225c47854fd8053e37209";
    private static final Pattern AUTH_PARAM = Pattern.compile("(\\w+)=\"([^\"]*)\"");

    private final ServerSocket server;
    private final String password;
    private final List<String> requestLines = new CopyOnWriteArrayList<>();
    private volatile int status = 200;
    private volatile String body = "{\"status\": \"Worked\"}";

    FakeBlockClock(String password) throws IOException {
        this.password = password;
        this.server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(this::serve, "fake-blockclock");
        thread.setDaemon(true);
        thread.start();
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getLocalPort();
    }

    void respondWith(int status, String body) {
        this.status = status;
        this.body = body;
    }

    List<String> requestLines() {
        return requestLines;
    }

    @Override
    public void close() throws IOException {
        server.close();
    }

    private void serve() {
        while (!server.isClosed()) {
            try (Socket socket = server.accept()) {
                handle(socket);
            } catch (IOException e) {
                if (!server.isClosed()) {
                    throw new IllegalStateException(e);
                }
            }
        }
    }

    private void handle(Socket socket) throws IOException {
        var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
        String requestLine = in.readLine();
        String authorization = null;
        for (String header = in.readLine(); header != null && !header.isEmpty(); header = in.readLine()) {
            if (header.regionMatches(true, 0, "Authorization:", 0, "Authorization:".length())) {
                authorization = header;
            }
        }

        String response;
        if (password != null && !isAuthorized(requestLine, authorization)) {
            response = "HTTP/1.0 401 NA\r\nContent-Type: text/plain\r\n"
                + "WWW-Authenticate: Digest realm=\"" + REALM + "\", nonce=\"" + NONCE + "\"\r\n\r\n";
        } else {
            requestLines.add(requestLine);
            response = "HTTP/1.0 " + status + " NA\r\nContent-Type: application/json\r\n\r\n" + body;
        }
        socket.getOutputStream().write(response.getBytes(StandardCharsets.ISO_8859_1));
    }

    private boolean isAuthorized(String requestLine, String authorization) {
        if (authorization == null) {
            return false;
        }
        Map<String, String> params = new HashMap<>();
        Matcher matcher = AUTH_PARAM.matcher(authorization);
        while (matcher.find()) {
            params.put(matcher.group(1), matcher.group(2));
        }
        String path = requestLine.substring(requestLine.indexOf(' ') + 1, requestLine.lastIndexOf(" HTTP/"));
        String expected = md5(md5(params.get("username") + ":" + REALM + ":" + password)
            + ":" + NONCE + ":" + md5("GET:" + params.get("uri")));
        return path.equals(params.get("uri")) && expected.equals(params.get("response"));
    }

    private static String md5(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
