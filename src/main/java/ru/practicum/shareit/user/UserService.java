package ru.practicum.shareit.user;

import java.util.List;

public interface UserService {
    List<UserDto> getAllUsers();

    UserDto saveUser(User user);

    UserDto updateUser(User user);

    UserDto getUser(Long userId);

    void deleteUser(Long userId);
}
