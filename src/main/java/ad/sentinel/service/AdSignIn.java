package ad.sentinel.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Connects the desktop to the feed server's AD sign-in endpoints over HTTPS. */
public final class AdSignIn {
    public record Session(String username, String token, int expiresIn) {
        @Override public String toString() { return username; }
    }

    private final URI endpoint;
    private final String routePrefix;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();

    public AdSignIn(String feedUrl) {
        endpoint = URI.create(feedUrl);
        if (!"https".equalsIgnoreCase(endpoint.getScheme()) || endpoint.getHost() == null
                || endpoint.getUserInfo() != null || endpoint.getQuery() != null || endpoint.getFragment() != null
                || !("/api/wazuh/alerts".equals(endpoint.getRawPath())
                || "/ad/api/wazuh/alerts".equals(endpoint.getRawPath()))) {
            throw new IllegalArgumentException("Configure the HTTPS Wazuh feed URL before signing in.");
        }
        routePrefix = endpoint.getRawPath().startsWith("/ad/") ? "/ad" : "";
    }

    public CompletableFuture<Session> signIn(String username, String password) {
        String form = "username=" + URLEncoder.encode(username, StandardCharsets.UTF_8)
                + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8);
        var request = request("/api/auth/sign-in")
                .header("Content-Type", "application/x-www-form-urlencoded; charset=utf-8")
                .header("Accept", "text/tab-separated-values")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream()).handle((response, error) -> {
            if (error != null) {
                throw failure("Could not reach the sign-in service.");
            }
            try (var body = response.body()) {
                switch (response.statusCode()) {
                    case 400, 401, 403 -> throw failure("Check your lab account, password and feed access.");
                    case 429 -> throw failure("Too many attempts. Wait before trying again.");
                    case 200 -> { return parse(new String(body.readNBytes(513), StandardCharsets.UTF_8)); }
                    default -> throw failure("The sign-in service is unavailable.");
                }
            } catch (IOException e) {
                throw failure("Could not read the sign-in response.");
            }
        });
    }

    public CompletableFuture<Void> signOut(Session session) {
        var request = request("/api/auth/sign-out").header("Authorization", "Bearer " + session.token())
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.discarding()).thenAccept(response -> {
            if (response.statusCode() != 204) {
                throw failure("The server could not confirm sign-out.");
            }
        });
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(endpoint.resolve(routePrefix + path)).timeout(Duration.ofSeconds(20));
    }

    static Session parse(String reply) {
        var fields = reply.split("\\t", -1);
        if (fields.length != 3 || !fields[0].matches("[a-z0-9_.-]{1,64}@lab\\.local")
                || !fields[1].matches("[A-Za-z0-9_-]{43}") || !fields[2].matches("[1-9][0-9]{0,4}\\n")) {
            throw failure("The server returned an invalid sign-in response.");
        }
        int seconds = Integer.parseInt(fields[2].strip());
        if (seconds > 8 * 60 * 60) {
            throw failure("The server returned an invalid session lifetime.");
        }
        return new Session(fields[0], fields[1], seconds);
    }

    private static CompletionException failure(String message) {
        return new CompletionException(new IOException(message));
    }
}
