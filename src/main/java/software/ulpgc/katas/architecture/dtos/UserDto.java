package software.ulpgc.katas.architecture.dtos;

import software.ulpgc.katas.architecture.model.User;

public record UserDto(String gender, Name name, String email, Dob dob, String nat) {

    public record Name(String title, String first, String last) {}

    public record Dob(String date, Integer age) {}

    public boolean isValid() {
        return hasText(gender) && hasText(email) && hasText(nat) && name != null
                && hasText(name.first()) && hasText(name.last()) && dob != null && dob.age() != null;
    }

    public User toUser() {
        return new User(name.first().trim() + " " + name.last().trim(), email.trim(), gender, dob.age(), nat);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
