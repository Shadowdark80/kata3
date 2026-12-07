package software.ulpgc.katas.infrastructure;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.dtos.UserDto;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HttpUserLoaderTest {
    private static final Duration TIMEOUT = Duration.ofMillis(500);
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        respond("/api", 200, TestData.RESPONSE);
        respond("/broken", 500, "{\"error\":\"Uh oh, something has gone wrong\"}");
        respond("/invalid", 200, "{\"results\":[{\"gender\":\"male\",");
        respond("/empty", 200, "");
        respond("/no-results", 200, "{\"error\":\"no results\"}");
        server.createContext("/slow", exchange -> sleep(2000));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void loadsTheResultsOfASuccessfulResponse() {
        List<UserDto> users = loaderFor("/api").load();
        assertEquals(3, users.size());
        assertEquals("Figueroa", users.getFirst().name().last());
        assertEquals(81, users.getFirst().dob().age());
    }

    @Test
    void serverErrorIsReportedAsHttpErrorBeforeParsing() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> loaderFor("/broken").load());
        assertTrue(e.getMessage().contains("500"));
    }

    @Test
    void unknownPathIsReportedAsHttpError() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> loaderFor("/missing").load());
        assertTrue(e.getMessage().contains("404"));
    }

    @Test
    void malformedJsonIsReportedAsInvalidJson() {
        assertThrows(IllegalArgumentException.class, () -> loaderFor("/invalid").load());
    }

    @Test
    void emptyBodyOrMissingResultsIsReportedAsInvalidJson() {
        assertThrows(IllegalArgumentException.class, () -> loaderFor("/empty").load());
        assertThrows(IllegalArgumentException.class, () -> loaderFor("/no-results").load());
    }

    @Test
    void slowServerIsReportedAsTimeout() {
        UncheckedIOException e = assertThrows(UncheckedIOException.class, () -> loaderFor("/slow").load());
        assertInstanceOf(HttpTimeoutException.class, e.getCause());
    }

    @Test
    void refusedConnectionIsReportedAsConnectionFailure() throws IOException {
        HttpUserLoader loader = new HttpUserLoader("http://localhost:" + freePort() + "/api", TIMEOUT);
        UncheckedIOException e = assertThrows(UncheckedIOException.class, loader::load);
        assertFalse(e.getCause() instanceof HttpTimeoutException);
    }

    private HttpUserLoader loaderFor(String path) {
        return new HttpUserLoader("http://localhost:" + server.getAddress().getPort() + path, TIMEOUT);
    }

    private void respond(String path, int status, String body) {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
        });
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) { return socket.getLocalPort(); }
    }

    private static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
