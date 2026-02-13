package my.org.notes.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRequest(
        @NotBlank(message = "Имя обязательно")
        String username,

        @NotBlank(message = "пароль обязателен")
        String password
) { }
