package my.org.notes.service.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.UserDto;
import my.org.notes.dto.UserRequest;
import my.org.notes.model.User;
import my.org.notes.repository.UserJpaRepository;
import my.org.notes.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {
    UserJpaRepository userJpaRepository;

    @Override
    @Transactional
    public Optional<Long> saveUser(UserRequest userRequest) {
        if (userJpaRepository.findByUsername(userRequest.username()).isPresent()) {
            return Optional.empty();
        }

        User user = new User();
        user.setUsername(userRequest.username());
        user.setPassword(userRequest.password());
        userJpaRepository.save(user);

        return Optional.of(user.getId());
    }

    @Override
    public Optional<Long> authenticateUser(UserRequest userRequest) {
        var optionalUser = userJpaRepository.findByUsername(userRequest.username());

        if (optionalUser.isEmpty() || !optionalUser.get().password().equals(userRequest.password()))
            return Optional.empty();
        return Optional.of(optionalUser.get().id());
    }

    @Override
    public UserDto getUser(Long userId) {
        return userJpaRepository.findUserById(userId);
    }
}
