package software.ulpgc.katas.architecture.model;

import java.util.List;
import java.util.Map;

public record UserReport(int totalReceived,
                         int validUsers,
                         int discardedUsers,
                         double averageAge,
                         Map<String, Long> countByGender,
                         Map<String, Long> countByNationality,
                         List<User> users) {
}
