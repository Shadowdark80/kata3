package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.katas.architecture.dtos.RandomUserResponse;
import software.ulpgc.katas.architecture.dtos.UserDto;

import java.util.List;

public class GsonUserDeserializer {
    private final Gson gson = new Gson();

    public List<UserDto> deserialize(String json) {
        try {
            return resultsOf(gson.fromJson(json, RandomUserResponse.class));
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("The response is not valid Random User JSON: " + e.getMessage(), e);
        }
    }

    private List<UserDto> resultsOf(RandomUserResponse response) {
        if (response == null || response.results() == null) throw new JsonParseException("no 'results' array found");
        return response.results();
    }
}
