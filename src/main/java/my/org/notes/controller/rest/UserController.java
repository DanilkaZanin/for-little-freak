package my.org.notes.controller.rest;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.UserRequest;
import my.org.notes.exception.UserCreateException;
import my.org.notes.exception.UserNotFoundException;
import my.org.notes.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @PostMapping("/create")
    public Long createUser(@RequestBody @Valid UserRequest userRequest) {
        return userService.saveUser(userRequest).orElseThrow(() -> new UserCreateException("User create exception"));
    }

    @PostMapping("login")
    public Long loginUser(@RequestBody @Valid UserRequest userRequest) {
        return userService.authenticateUser(userRequest).orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
