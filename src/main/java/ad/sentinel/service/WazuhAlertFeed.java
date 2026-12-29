package ad.sentinel.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** A sanitized snapshot from the shared backend or local collector. */
public final class WazuhAlertFeed {
    public static final class AccessDenied extends IOException {
        private final int status;

        private AccessDenied(int status) {
            super("Shared Wazuh feed denied access");
            this.status = status;
        }

        public boolean sessionEnded() { return status == 401; }
    }

    public record Agent(String id, String name, List<String> groups) {}

    public record Scope(String key, String value) {
        public static final Scope ALL = new Scope("", "");

        public Scope {
            if (!(key.isEmpty() && value.isEmpty())
                    && !(key.equals("agent") && value.matches("[0-9]{3,12}"))
                    && !(key.equals("group") && value.matches("[a-zA-Z0-9_.-]{1,128}"))) {
                throw new IllegalArgumentException("Invalid alert scope");
            }
        }
    }

    public record Snapshot(Instant refreshed, List<String[]> rows, List<Agent> agents) {
        public boolean recent() {
            return refreshed.plusSeconds(60).isAfter(Instant.now());
        }
    }

    private final Path file;
    private final HttpClient client;
    private final HttpRequest request;

    public WazuhAlertFeed(String filename) {
        file = Path.of(filename);
        client = null;
        request = null;
    }

    private WazuhAlertFeed(URI endpoint, String token) {
        if (!"https".equalsIgnoreCase(endpoint.getScheme()) || endpoint.getHost() == null
                || endpoint.getUserInfo() != null || endpoint.getFragment() != null
                || endpoint.getQuery() != null || token == null || token.isBlank()) {
            throw new IllegalArgumentException("Shared Wazuh feed requires an HTTPS endpoint and a token");
        }
        file = null;
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
        request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(8))
                .header("Authorization", "Bearer " + token).GET().build();
    }

    public static boolean configured() {
        return !System.getProperty("adlyzis.wazuh.url", "").isBlank()
                || !System.getProperty("adlyzis.wazuh.alerts", "").isBlank();
    }

    public static WazuhAlertFeed configuredFeed(String sessionToken) {
        String url = System.getProperty("adlyzis.wazuh.url", "");
        return url.isBlank() ? new WazuhAlertFeed(System.getProperty("adlyzis.wazuh.alerts"))
                : new WazuhAlertFeed(URI.create(url), sessionToken == null
                        ? System.getenv("ADLYZIS_WAZUH_TOKEN") : sessionToken);
    }

    public static boolean sharedConfigured() {
        return !System.getProperty("adlyzis.wazuh.url", "").isBlank();
    }

    private List<String> readLines(Scope scope) throws IOException {
        if (file != null) {
            return Files.readAllLines(file);
        }
        try {
            var scoped = scope.equals(Scope.ALL) ? request : HttpRequest
                    .newBuilder(request, (name, value) -> true)
                    .uri(URI.create(request.uri() + "?" + scope.key() + "=" + scope.value()))
                    .build();
            var response = client.send(scoped, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                throw new AccessDenied(response.statusCode());
            }
            var body = response.body();
            if (response.statusCode() != 200 || body.length > 8 * 1024 * 1024) {
                throw new IOException("Shared Wazuh feed returned an invalid response");
            }
            return new String(body, StandardCharsets.UTF_8).lines().toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Shared Wazuh feed request was interrupted", e);
        }
    }

    public Snapshot read() throws IOException {
        return read(Scope.ALL);
    }

    public Snapshot read(Scope scope) throws IOException {
        try {
            List<String> lines = readLines(scope);
            if (!lines.isEmpty() && lines.getFirst().startsWith("adlyzis-wazuh-v2\t")) {
                return readShared(lines);
            }
            if (lines.isEmpty() || lines.size() > 51) {
                throw new IOException("Invalid Wazuh snapshot size");
            }
            var rows = new ArrayList<String[]>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split("\\t", -1);
                if (fields.length != 3 || !fields[1].matches("[0-9]{1,2}") || !fields[2].matches("[0-9]+")) {
                    throw new IOException("Invalid Wazuh event row");
                }
                rows.add(eventRow(fields[0], fields[1], fields[2], "WS01"));
            }
            return new Snapshot(Instant.parse(lines.get(0)), List.copyOf(rows), List.of());
        } catch (DateTimeParseException e) {
            throw new IOException("Invalid Wazuh event timestamp", e);
        }
    }

    private static Snapshot readShared(List<String> lines) throws IOException {
        if (lines.size() > 10051) {
            throw new IOException("Shared Wazuh snapshot exceeds the supported size");
        }
        var agents = new LinkedHashMap<String, Agent>();
        var rows = new ArrayList<String[]>();
        for (String line : lines.subList(1, lines.size())) {
            var fields = line.split("\\t", -1);
            if (fields.length == 4 && fields[0].equals("agent") && fields[1].matches("[0-9]{3,12}")
                    && agents.putIfAbsent(fields[1], new Agent(fields[1], fields[2],
                        List.of(fields[3].split(",")))) == null) {
                continue;
            }
            if (fields.length != 5 || !fields[0].equals("alert") || rows.size() == 50
                    || !fields[2].matches("[0-9]{1,2}") || !fields[3].matches("[0-9]+")
                    || !agents.containsKey(fields[4])) {
                throw new IOException("Invalid shared Wazuh snapshot row");
            }
            rows.add(eventRow(fields[1], fields[2], fields[3], agents.get(fields[4]).name()));
        }
        return new Snapshot(Instant.parse(lines.getFirst().substring("adlyzis-wazuh-v2\t".length())),
                List.copyOf(rows), List.copyOf(agents.values()));
    }

    private static String[] eventRow(String time, String level, String rule, String agent) {
        return new String[]{Instant.parse(time).toString().replace('T', ' '), "L" + level, "4625",
                "Windows failed sign-in · Wazuh rule " + rule, "Redacted", "—", agent};
    }
}
