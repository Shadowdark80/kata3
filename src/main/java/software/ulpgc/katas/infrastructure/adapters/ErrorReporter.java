package software.ulpgc.katas.infrastructure.adapters;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ErrorReporter {

    public interface Task {
        void run() throws IOException;
    }

    public void run(Task task) {
        try {
            task.run();
        } catch (IllegalStateException e) {
            report("HTTP error", e);
        } catch (UncheckedIOException e) {
            report("Connection failure or timeout", e);
        } catch (IllegalArgumentException e) {
            report("Invalid JSON response", e);
        } catch (IOException e) {
            report("Could not write the output file", e);
        }
    }

    private void report(String kind, Exception e) {
        System.err.println(kind + ": " + e.getMessage());
    }
}
