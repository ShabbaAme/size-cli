package edu.sizecli;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class SizeServer {
    private static final String[] UNITS = {"B", "KiB", "MiB", "GiB", "TiB", "PiB", "EiB"};

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", SizeServer::handle);
        server.start();
        System.out.println("Size server listening on port 8080");
    }

    private static void handle(HttpExchange request) throws IOException {
        try (request) {
            if (!request.getRequestMethod().equals("GET")) {
                request.getResponseHeaders().set("Allow", "GET");
                respond(request, 405, "Use GET");
                return;
            }
            switch (request.getRequestURI().getPath()) {
                case "/" -> respond(request, 200, "Convert bytes: GET /format?bytes=1536");
                case "/health" -> respond(request, 200, "ok");
                case "/format" -> {
                    String query = request.getRequestURI().getRawQuery();
                    if (query == null || !query.matches("bytes=[0-9]{1,19}")) {
                        respond(request, 400, "Expected a non-negative integer: ?bytes=1536");
                        return;
                    }
                    try {
                        respond(request, 200, format(Long.parseLong(query.substring(6))));
                    } catch (NumberFormatException e) {
                        respond(request, 400, "Number is too large");
                    }
                }
                default -> respond(request, 404, "Not found");
            }
        }
    }

    private static String format(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double size = bytes;
        int unit = 0;
        while (size >= 1024 && unit < UNITS.length - 1) {
            size /= 1024;
            unit++;
        }
        return String.format(Locale.ROOT, "%.1f %s", size, UNITS[unit]);
    }

    private static void respond(HttpExchange request, int status, String text) throws IOException {
        byte[] body = (text + "\n").getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        request.sendResponseHeaders(status, body.length);
        request.getResponseBody().write(body);
    }
}
