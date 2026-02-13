package my.org.notes.dto;

import java.io.Serializable;

public record UserDto (
        Long id,
        String username,
        String password
) implements Serializable {
}
