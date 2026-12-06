import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Local demonstration fixture. Run with java demo/LookupDemo.java from the project root. */
class LookupDemo {
    private static final int PORT = 8089;

    public static void main(String[] args) throws IOException {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/search", LookupDemo::search);
        server.start();
        System.out.println("Local demo search endpoint: http://127.0.0.1:" + PORT + "/search");
        System.out.println("Search for Demo Park, Demo Empty, Demo 404 or Demo 500. Stop with Ctrl+C to go offline.");
    }

    private static void search(HttpExchange exchange) throws IOException {
        String query = URLDecoder.decode(exchange.getRequestURI().getRawQuery(), StandardCharsets.UTF_8);
        int status = query.contains("Demo 404") ? 404 : query.contains("Demo 500") ? 500 : 200;
        String body = switch (status) {
            case 404 -> "{\"error\":\"Not found\"}";
            case 500 -> "{\"error\":\"Service unavailable\"}";
            default -> query.contains("Demo Empty") ? "[]" : "[{\"display_name\":\"Demo Park, Subang Jaya, Malaysia\"}]";
        };
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
        System.out.println("HTTP " + status + " " + body);
    }
}
