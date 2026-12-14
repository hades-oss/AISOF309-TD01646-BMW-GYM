package com.bmwgym.utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Tu dong khoi dong HTTP Server noi bo phuc vu thu muc website BMW-Completed-main
 * neu cong 8080 chua duoc mo san (giup chay truc tiep trong Apache NetBeans chi voi 1 click).
 */
public class EmbeddedWebServer {

    private static HttpServer server;
    private static boolean startedByUs = false;

    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    static {
        MIME_TYPES.put("html", "text/html; charset=UTF-8");
        MIME_TYPES.put("htm", "text/html; charset=UTF-8");
        MIME_TYPES.put("css", "text/css; charset=UTF-8");
        MIME_TYPES.put("js", "application/javascript; charset=UTF-8");
        MIME_TYPES.put("mjs", "application/javascript; charset=UTF-8");
        MIME_TYPES.put("json", "application/json; charset=UTF-8");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("gif", "image/gif");
        MIME_TYPES.put("webp", "image/webp");
        MIME_TYPES.put("avif", "image/avif");
        MIME_TYPES.put("svg", "image/svg+xml");
        MIME_TYPES.put("ico", "image/x-icon");
        MIME_TYPES.put("woff", "font/woff");
        MIME_TYPES.put("woff2", "font/woff2");
    }

    public static synchronized void ensureStarted(String baseUrl, String configuredWebDir) {
        if (isServerReachable(baseUrl + "/login.html")) {
            System.out.println("[BMW-GYM Server] Da phat hien server dang chay tai: " + baseUrl);
            return;
        }

        Path webRoot = resolveWebDirectory(configuredWebDir);
        if (webRoot == null || !Files.isDirectory(webRoot)) {
            throw new IllegalStateException(
                    "Khong tim thay thu muc website 'BMW-Completed-main'! " +
                    "Hay dat thu muc 'bmw-gym-junit5-automation' ngang hang voi 'BMW-Completed-main' " +
                    "hoac truyen tham so -DwebDir=/duong/dan/toi/BMW-Completed-main"
            );
        }

        try {
            URI uri = URI.create(baseUrl);
            int port = uri.getPort() > 0 ? uri.getPort() : 8080;
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
            server.createContext("/", new StaticFileHandler(webRoot));
            server.setExecutor(null);
            server.start();
            startedByUs = true;
            System.out.println("[BMW-GYM Server] Da tu dong khoi dong website tai " + baseUrl + " tu thu muc: " + webRoot.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Khong the khoi dong HTTP Server noi bo cho BMW-GYM: " + e.getMessage(), e);
        }
    }

    public static synchronized void stopIfStartedByUs() {
        if (startedByUs && server != null) {
            server.stop(0);
            server = null;
            startedByUs = false;
            System.out.println("[BMW-GYM Server] Da dung HTTP Server noi bo.");
        }
    }

    private static boolean isServerReachable(String testUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(testUrl).toURL().openConnection();
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            return code >= 200 && code < 400;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static Path resolveWebDirectory(String configuredWebDir) {
        if (configuredWebDir != null && !configuredWebDir.isBlank()) {
            Path custom = Paths.get(configuredWebDir);
            if (Files.isDirectory(custom)) {
                return custom;
            }
        }

        Path[] candidates = new Path[]{
                Paths.get("../BMW-Completed-main"),
                Paths.get("BMW-Completed-main"),
                Paths.get("../../BMW-Completed-main")
        };

        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate) && Files.exists(candidate.resolve("login.html"))) {
                return candidate.normalize();
            }
        }
        return null;
    }

    private static class StaticFileHandler implements HttpHandler {
        private final Path rootDir;

        StaticFileHandler(Path rootDir) {
            this.rootDir = rootDir.toAbsolutePath().normalize();
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String rawPath = exchange.getRequestURI().getPath();
            if (rawPath == null || rawPath.equals("/")) {
                rawPath = "/index.html";
            }

            String relativePath = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;
            Path targetFile = rootDir.resolve(relativePath).normalize();

            if (!targetFile.startsWith(rootDir) || !Files.exists(targetFile) || Files.isDirectory(targetFile)) {
                byte[] notFound = "404 Not Found".getBytes();
                exchange.sendResponseHeaders(404, notFound.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound);
                }
                return;
            }

            String fileName = targetFile.getFileName().toString();
            String ext = "";
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                ext = fileName.substring(dotIndex + 1).toLowerCase();
            }
            String contentType = MIME_TYPES.getOrDefault(ext, "application/octet-stream");

            byte[] content = Files.readAllBytes(targetFile);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        }
    }
}
