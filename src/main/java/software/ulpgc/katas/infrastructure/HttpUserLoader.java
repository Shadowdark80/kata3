package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.dtos.UserDto;
import software.ulpgc.katas.architecture.ports.in.UserLoader;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class HttpUserLoader implements UserLoader {
    private final URI uri;
    private final Duration timeout;
    private final HttpClient client;
    private final GsonUserDeserializer deserializer = new GsonUserDeserializer();

    public HttpUserLoader(String url, Duration timeout) {
        this.uri = URI.create(url);
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<UserDto> load() {
        return deserializer.deserialize(bodyOf(send()));
    }

    private HttpResponse<String> send() {
        try {
            return client.send(request(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not get a response from " + uri + " (" + e + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UncheckedIOException(new InterruptedIOException("Request to " + uri + " interrupted"));
        }
    }

    private HttpRequest request() {
        return HttpRequest.newBuilder(uri).timeout(timeout).header("Accept", "application/json").GET().build();
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() / 100 == 2) return response.body();
        throw new IllegalStateException("HTTP " + response.statusCode() + " received from " + uri);
    }
}
