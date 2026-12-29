package ru.practicum.shareit.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<User> findAll();

    User save(User user);

    User updateUser(Long id, User user);

    Optional<User> getUser(Long userId);

    void deleteUser(Long userId);

    boolean containsName(String login);

    boolean containsEmail(String email);
}
