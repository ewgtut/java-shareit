package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    public List<UserDto> getAllUsers() {
        return users.findAll();
    }

    public UserDto saveUser(UserDto user) {
        validateUser(user);
        checkIfUserFieldsAreUnique(user);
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

    private void validateUser(UserDto user) {
        final String emailPattern = "^(.+)@(\\S+)$";

        ValidationException err = null;
        if (user.getEmail() == null || user.getEmail().isBlank() || !user.getEmail().contains("@")) {
            err = new ValidationException("E-mail не может быть пустым");
        }
        if (!Pattern.compile(emailPattern).matcher(user.getEmail()).matches()) {
            err = new ValidationException("E-mail не правильного формата!");
        }
        if (user.getName() == null || user.getName().isBlank() || user.getName().contains(" ")) {
            err = new ValidationException("Name не может быть пустым или с пробелом");
        }
        if (err != null) {
            throw err;
        }
    }

    private void checkIfUserFieldsAreUnique(UserDto user) {
        ConflictException err = null;
        if (users.containsName(user.getName())) {
            err = new ConflictException("Такое имя уже существует!");
        }
        if (users.containsEmail(user.getEmail())) {
            err = new ConflictException("Такое имя почты уже существует!");
        }
        if (err != null) {
            throw err;
        }
    }
}

