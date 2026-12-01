import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;

/** Educational Java 27 invoice API: it does NOT execute visitor-submitted source code. */
public final class InvoiceServer {
    private static final int MAX_URI_LENGTH = 1024;
    private static final BigDecimal MAX_QUANTITY = new BigDecimal("10000");
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000");
    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("1000000000");
    private static final Set<String> ALLOWED_UNITS = Set.of("pcs", "kg", "g", "lb", "L");
    private static final Set<String> ALLOWED_CORS_ORIGINS = configuredCorsOrigins();

    public static void main(String[] args) throws Exception {
        if (Runtime.version().feature() < 27 && !"1".equals(System.getenv("ALLOW_OLD_JAVA_FOR_TESTS"))) {
            throw new IllegalStateException("Java 27+ is required for production");
        }
        int port = serverPort();
        String bindAddress = System.getenv().getOrDefault("BIND_ADDRESS", "127.0.0.1");
        HttpServer server = HttpServer.create(new InetSocketAddress(bindAddress, port), 32);
        server.createContext("/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) { send(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}"); return; }
            send(exchange, 200, "application/json", "{\"status\":\"ok\",\"javaVersion\":\"" + escape(Runtime.version().toString()) + "\",\"javaFeature\":" + Runtime.version().feature() + "}");
        });
        server.createContext("/api/invoice", InvoiceServer::handleInvoice);
        server.createContext("/", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) { send(exchange, 405, "text/plain", "Method not allowed"); return; }
            if (!"/".equals(exchange.getRequestURI().getPath())) { send(exchange, 404, "text/plain", "Not found"); return; }
            try {
                send(exchange, 200, "text/html", Files.readString(Path.of("web/index.html")));
            } catch (IOException ex) {
                sendError(exchange, 500, "Frontend unavailable");
            }
        });
        server.setExecutor(Executors.newFixedThreadPool(8));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(1);
        }));
        server.start();
        System.out.println("Invoice API listening on port " + port + " with Java " + Runtime.version());
    }

    private static void handleInvoice(HttpExchange exchange) throws IOException {
        applyCors(exchange);
        String method = exchange.getRequestMethod();
        if ("OPTIONS".equals(method)) {
            if (!isCorsAllowed(exchange)) { send(exchange, 403, "application/json", "{\"error\":\"Origin not allowed\"}"); return; }
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            send(exchange, 204, "application/json", "");
            return;
        }
        if (!isCorsAllowed(exchange)) { send(exchange, 403, "application/json", "{\"error\":\"Origin not allowed\"}"); return; }
        if (!"GET".equals(method)) { send(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}"); return; }
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null || query.length() > MAX_URI_LENGTH) { sendError(exchange, 400, "Invalid query"); return; }
        try {
            Map<String, String> params = new HashMap<>();
            for (String item : query.split("&", -1)) {
                String[] parts = item.split("=", 2);
                if (parts.length != 2) throw new IllegalArgumentException("Invalid query parameter");
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                if (!key.equals("quantity") && !key.equals("price") && !key.equals("discount") && !key.equals("unit")) throw new IllegalArgumentException("Unexpected parameter");
                if (params.putIfAbsent(key, value) != null) throw new IllegalArgumentException("Duplicate parameter");
            }
            String unit = params.getOrDefault("unit", "pcs");
            if (!ALLOWED_UNITS.contains(unit)) throw new IllegalArgumentException("Invalid unit: use pcs, kg, g, lb, or L");
            BigDecimal quantity = quantity(params, unit);
            BigDecimal price = value(params, "price", MAX_PRICE);
            BigDecimal discount = value(params, "discount", MAX_DISCOUNT);
            BigDecimal subtotal = quantity.multiply(price).setScale(2, RoundingMode.HALF_UP);
            if (discount.compareTo(subtotal) > 0) throw new IllegalArgumentException("Discount exceeds subtotal");
            BigDecimal total = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
            String json = "{\"quantity\":" + formatDecimal(quantity) + ",\"unit\":\"" + escape(unit) + "\",\"unitPrice\":" + formatDecimal(price)
                + ",\"subtotal\":" + subtotal.toPlainString() + ",\"discount\":" + formatDecimal(discount)
                + ",\"total\":" + total.toPlainString() + ",\"engine\":\"Java\",\"javaFeature\":" + Runtime.version().feature() + "}";
            send(exchange, 200, "application/json", json);
        } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, ex.getMessage());
        } catch (RuntimeException ex) {
            sendError(exchange, 500, "Unexpected server error");
        }
    }

    private static int serverPort() {
        try {
            int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
            if (port < 1 || port > 65535) throw new IllegalArgumentException("PORT must be between 1 and 65535");
            return port;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("PORT must be an integer");
        }
    }

    private static Set<String> configuredCorsOrigins() {
        String configured = System.getenv("CORS_ALLOWED_ORIGINS");
        if (configured == null || configured.isBlank()) return Set.of();
        return new HashSet<>(Arrays.stream(configured.split(","))
            .map(String::trim)
            .filter(value -> !value.isEmpty())
            .toList());
    }

    private static boolean isCorsAllowed(HttpExchange exchange) {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        return origin == null || ALLOWED_CORS_ORIGINS.contains(origin);
    }

    private static void applyCors(HttpExchange exchange) {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin != null && ALLOWED_CORS_ORIGINS.contains(origin)) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
            exchange.getResponseHeaders().set("Vary", "Origin");
        }
    }

    private static BigDecimal value(Map<String, String> params, String key, BigDecimal max) {
        String raw = params.get(key);
        if (raw == null || !raw.matches("(?:0|[1-9][0-9]{0,9})(?:\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Invalid " + key + ": use a nonnegative decimal with at most 2 fraction digits");
        }
        BigDecimal result = new BigDecimal(raw);
        if (result.compareTo(max) > 0) throw new IllegalArgumentException(key + " exceeds allowed maximum");
        return result;
    }

    private static BigDecimal quantity(Map<String, String> params, String unit) {
        String raw = params.get("quantity");
        String pattern = unit.equals("pcs")
            ? "(?:0|[1-9][0-9]{0,9})"
            : "(?:0|[1-9][0-9]{0,9})(?:\\.[0-9]{1,2})?";
        if (raw == null || !raw.matches(pattern)) {
            throw new IllegalArgumentException(unit.equals("pcs")
                ? "Invalid quantity for pcs: use a nonnegative whole number"
                : "Invalid quantity: use a nonnegative decimal with at most 2 fraction digits");
        }
        BigDecimal result = new BigDecimal(raw);
        if (result.compareTo(MAX_QUANTITY) > 0) throw new IllegalArgumentException("quantity exceeds allowed maximum");
        return result;
    }

    private static String formatDecimal(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static void sendError(HttpExchange exchange, int status, String error) throws IOException {
        send(exchange, status, "application/json", "{\"error\":\"" + escape(error) + "\"}");
    }
    private static String escape(String input) {
        return input.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
    private static void send(HttpExchange exchange, int status, String mime, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", mime + "; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; frame-ancestors https://www.speedlink3.net https://speedlink3.net");
        // HTML contains its own styles/script; allow inline only for trusted, server-owned HTML.
        if (mime.equals("text/html")) exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; connect-src 'self'; frame-ancestors https://www.speedlink3.net https://speedlink3.net; base-uri 'none'; form-action 'none'");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) { out.write(bytes); }
    }
}
