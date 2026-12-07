package software.ulpgc.katas.infrastructure;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpTimeoutException;

public class ErrorReporter {

    public interface Task {
        void run() throws IOException;
    }

    public int run(Task task) {
        try {
            task.run();
            return 0;
        } catch (IllegalStateException e) {
            return fail(2, "HTTP error", e);
        } catch (UncheckedIOException e) {
            return e.getCause() instanceof HttpTimeoutException ? fail(3, "Timeout", e) : fail(4, "Connection failure", e);
        } catch (IllegalArgumentException e) {
            return fail(5, "Invalid JSON response", e);
        } catch (IOException e) {
            return fail(6, "Could not write the output file", e);
        }
    }

    private int fail(int exitCode, String kind, Exception e) {
        System.err.println(kind + ": " + e.getMessage());
        return exitCode;
    }
}
