package gym.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class StaticHandler implements HttpHandler {
    private final Path webFolder = Path.of("src", "main", "resources", "web");

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requested = exchange.getRequestURI().getPath();
        if (requested.equals("/")) requested = "/index.html";

        Path file = webFolder.resolve(requested.substring(1)).normalize();
        if (!file.startsWith(webFolder) || !Files.exists(file) || Files.isDirectory(file)) {
            byte[] notFound = "Not found".getBytes();
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream out = exchange.getResponseBody()) { out.write(notFound); }
            return;
        }

        String type = "text/plain";
        if (requested.endsWith(".html")) type = "text/html; charset=UTF-8";
        if (requested.endsWith(".css")) type = "text/css; charset=UTF-8";
        if (requested.endsWith(".js")) type = "application/javascript; charset=UTF-8";

        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
    }
}
