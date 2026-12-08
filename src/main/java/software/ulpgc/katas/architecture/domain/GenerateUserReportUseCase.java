package software.ulpgc.katas.architecture.domain;

import software.ulpgc.katas.architecture.dtos.UserDto;
import software.ulpgc.katas.architecture.model.User;
import software.ulpgc.katas.architecture.model.UserReport;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GenerateUserReportUseCase {

    public UserReport execute(List<UserDto> records) {
        if (records == null) throw new IllegalArgumentException("The user records cannot be null.");
        List<User> users = validUsersOf(records);
        return new UserReport(records.size(), users.size(), records.size() - users.size(), averageAgeOf(users),
                countBy(users, User::gender), countBy(users, User::nationality), users);
    }

    private List<User> validUsersOf(List<UserDto> records) {
        return records.stream().filter(Objects::nonNull).filter(UserDto::isValid).map(UserDto::toUser).toList();
    }

    private double averageAgeOf(List<User> users) {
        double average = users.stream().mapToInt(User::age).average().orElse(0.0);
        return Math.round(average * 100.0) / 100.0;
    }

    private Map<String, Long> countBy(List<User> users, Function<User, String> key) {
        return users.stream().collect(Collectors.groupingBy(key, TreeMap::new, Collectors.counting()));
    }
}
