package software.ulpgc.katas;

import software.ulpgc.katas.architecture.domain.GenerateUserReportUseCase;
import software.ulpgc.katas.architecture.model.UserReport;
import software.ulpgc.katas.architecture.ports.in.UserLoader;
import software.ulpgc.katas.infrastructure.adapters.ErrorReporter;
import software.ulpgc.katas.infrastructure.adapters.GsonUserSerializer;
import software.ulpgc.katas.infrastructure.adapters.HttpUserLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class Main {

    private static final String DEFAULT_URL = "https://randomuser.me/api/?results=20&seed=kata3&inc=gender,name,email,dob,nat";
    private static final String DEFAULT_OUTPUT = "users_report.json";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    public static void main(String[] args) {
        UserLoader loader = new HttpUserLoader(args.length > 0 ? args[0] : DEFAULT_URL, TIMEOUT);
        Path output = Path.of(args.length > 1 ? args[1] : DEFAULT_OUTPUT);
        new ErrorReporter().run(() -> generate(loader, output));
    }

    private static void generate(UserLoader loader, Path output) throws IOException {
        UserReport report = new GenerateUserReportUseCase().execute(loader.load());
        try (OutputStream destination = Files.newOutputStream(output)) {
            new GsonUserSerializer().serializeToJson(report, destination);
        }
        System.out.println("Report written to " + output.toAbsolutePath());
    }
}
