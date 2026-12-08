package software.ulpgc.katas.architecture.ports.in;

import software.ulpgc.katas.architecture.dtos.UserDto;

import java.util.List;

public interface UserLoader {
    List<UserDto> load();
}
