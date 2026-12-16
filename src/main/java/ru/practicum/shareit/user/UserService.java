package ru.practicum.shareit.user;

import java.util.List;

public interface UserService {
    List<UserDto> getAllUsers();

    UserDto saveUser(UserDto user);

    UserDto updateUser(Long id, UserDto user);

    UserDto getUser(Long userId);

    void deleteUser(Long userId);

    boolean userExists(Long id);

    void checkIfUserExists(Long userId);
}
