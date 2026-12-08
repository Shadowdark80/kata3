    package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.katas.architecture.model.UserReport;
import software.ulpgc.katas.architecture.ports.out.ReportJsonSerializer;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class GsonUserSerializer implements ReportJsonSerializer {

    private final Gson gson;

    public GsonUserSerializer() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void serializeToJson(UserReport report, OutputStream destination) {
        if (destination == null) throw new IllegalArgumentException("The OutputStream cannot be null.");
        PrintWriter writer = new PrintWriter(destination, true, StandardCharsets.UTF_8);
        writer.println(gson.toJson(report));
    }
}
