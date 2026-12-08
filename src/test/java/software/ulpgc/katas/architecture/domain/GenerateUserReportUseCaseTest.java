package software.ulpgc.katas.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.dtos.UserDto;
import software.ulpgc.katas.architecture.model.User;
import software.ulpgc.katas.architecture.model.UserReport;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GenerateUserReportUseCaseTest {
    private final GenerateUserReportUseCase useCase = new GenerateUserReportUseCase();

    @Test
    void selectsFieldsAndComputesTheSummary() {
        List<UserDto> input = List.of(
                user("male", "Ernesto", "Figueroa", "ernesto.figueroa@example.com", 81, "MX"),
                user("male", "Vlade", "Glavaš", "vlade.glavas@example.com", 78, "RS"),
                user("female", "Josephine", "Ray", "josephine.ray@example.com", 67, "US"));

        UserReport expected = new UserReport(3, 3, 0, 75.33,
                Map.of("female", 1L, "male", 2L), Map.of("MX", 1L, "RS", 1L, "US", 1L),
                List.of(new User("Ernesto Figueroa", "ernesto.figueroa@example.com", "male", 81, "MX"),
                        new User("Vlade Glavaš", "vlade.glavas@example.com", "male", 78, "RS"),
                        new User("Josephine Ray", "josephine.ray@example.com", "female", 67, "US")));
        assertEquals(expected, useCase.execute(input));
    }

    @Test
    void discardsIncompleteAndNullRecords() {
        List<UserDto> input = Arrays.asList(
                user("female", "Ana", "Gil", "ana.gil@example.com", 30, "ES"),
                user("male", " ", "Ruiz", "x@example.com", 40, "ES"),
                new UserDto("male", new UserDto.Name("Mr", "Luis", "Paz"), "luis@example.com", null, "ES"),
                new UserDto("male", null, "nobody@example.com", new UserDto.Dob(null, 50), "ES"),
                null);

        UserReport report = useCase.execute(input);
        assertEquals(5, report.totalReceived());
        assertEquals(1, report.validUsers());
        assertEquals(4, report.discardedUsers());
        assertEquals(30.0, report.averageAge());
        assertEquals("Ana Gil", report.users().getFirst().fullName());
    }

    @Test
    void emptyInputProducesAnEmptyReport() {
        assertEquals(new UserReport(0, 0, 0, 0.0, Map.of(), Map.of(), List.of()), useCase.execute(List.of()));
    }

    @Test
    void rejectsNullInput() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(null));
    }

    private static UserDto user(String gender, String first, String last, String email, int age, String nat) {
        return new UserDto(gender, new UserDto.Name("", first, last), email, new UserDto.Dob("", age), nat);
    }
}
