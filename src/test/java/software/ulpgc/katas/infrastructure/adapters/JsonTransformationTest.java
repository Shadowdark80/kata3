package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.domain.GenerateUserReportUseCase;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTransformationTest {

    @Test
    void knownResponseProducesTheExpectedJson() {
        assertEquals(JsonParser.parseString(TestData.EXPECTED_REPORT), JsonParser.parseString(transform(TestData.RESPONSE)));
    }

    private String transform(String response) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        var report = new GenerateUserReportUseCase().execute(new GsonUserDeserializer().deserialize(response));
        new GsonUserSerializer().serializeToJson(report, output);
        return output.toString(StandardCharsets.UTF_8);
    }
}
