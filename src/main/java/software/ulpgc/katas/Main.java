package software.ulpgc.katas;

import software.ulpgc.katas.architecture.domain.GenerateUserReportUseCase;
import software.ulpgc.katas.architecture.model.UserReport;
import software.ulpgc.katas.architecture.ports.in.UserLoader;
import software.ulpgc.katas.infrastructure.ErrorReporter;
import software.ulpgc.katas.infrastructure.GsonUserSerializer;
import software.ulpgc.katas.infrastructure.HttpUserLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class Main {
    private static final String DEFAULT_URL = "https://randomuser.me/api/?results=20&seed=kata3&inc=gender,name,email,dob,nat";
    private static final String DEFAULT_OUTPUT = "users_report.json";
    private static final String DEFAULT_TIMEOUT_SECONDS = "10";

    public static void main(String[] args) {
        Duration timeout = Duration.ofSeconds(Long.parseLong(argument(args, 2, DEFAULT_TIMEOUT_SECONDS)));
        UserLoader loader = new HttpUserLoader(argument(args, 0, DEFAULT_URL), timeout);
        int exitCode = new ErrorReporter().run(() -> generate(loader, Path.of(argument(args, 1, DEFAULT_OUTPUT))));
        if (exitCode != 0) System.exit(exitCode);
    }

    private static void generate(UserLoader loader, Path output) throws IOException {
        UserReport report = new GenerateUserReportUseCase().execute(loader.load());
        try (OutputStream destination = Files.newOutputStream(output)) {
            new GsonUserSerializer().serializeToJson(report, destination);
        }
        System.out.printf("Report written to %s (%d received, %d valid, %d discarded)%n", output.toAbsolutePath(),
                report.totalReceived(), report.validUsers(), report.discardedUsers());
    }

    private static String argument(String[] args, int index, String defaultValue) {
        return args.length > index ? args[index] : defaultValue;
    }
}
