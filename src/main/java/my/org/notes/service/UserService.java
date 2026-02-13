package my.org.notes.service;

import my.org.notes.dto.UserDto;
import my.org.notes.dto.UserRequest;

import java.util.Optional;

public interface UserService {

    UserDto getUser(Long userId);
    Optional<Long> saveUser(UserRequest userRequest);
    Optional<Long> authenticateUser(UserRequest userRequest);

}
