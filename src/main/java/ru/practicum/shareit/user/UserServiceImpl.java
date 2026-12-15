package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NoSuchEntityException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    public List<UserDto> getAllUsers() {
        return users.findAll();
    }

    public UserDto saveUser(UserDto user) {
        return users.save(user);
    }

    public UserDto updateUser(User user) {
        if (userExists(user.getId())) {
            return users.updateUser(user);
        } else {
            throw new NoSuchEntityException("Нет такого пользователя!");
        }
    }

    public UserDto getUser(Long userId) {
        if (userExists(userId)) {
            return users.getUser(userId).get();
        } else {
            throw new NoSuchEntityException("Нет такого пользователя!");
        }
    }

    public void deleteUser(Long userId) {
        if (userExists(userId)) {
            users.deleteUser(userId);
        } else {
            throw new NoSuchEntityException("Нет такого пользователя!");
        }
    }

    private boolean userExists(Long id) {
        var user = users.getUser(id);
        return user.isPresent();
    }
}

