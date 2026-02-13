package my.org.notes.repository;

import my.org.notes.dto.UserDto;
import my.org.notes.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<User, Long> {
    Optional<UserDto> findByUsername(String username);

    Optional<Long> getUser_IdByUsername(String username);

    UserDto findUserById(Long id);
}
