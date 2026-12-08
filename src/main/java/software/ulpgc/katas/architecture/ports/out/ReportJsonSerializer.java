package software.ulpgc.katas.architecture.ports.out;

import software.ulpgc.katas.architecture.model.UserReport;

import java.io.OutputStream;

public interface ReportJsonSerializer {
    void serializeToJson(UserReport report, OutputStream destination);
}
