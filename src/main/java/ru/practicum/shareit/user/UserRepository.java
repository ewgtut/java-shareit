package ru.practicum.shareit.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<UserDto> findAll();

    UserDto save(UserDto user);

    UserDto updateUser(Long id, UserDto user);

    Optional<UserDto> getUser(Long userId);

    void deleteUser(Long userId);

    boolean containsName(String login);

    boolean containsEmail(String email);
}
