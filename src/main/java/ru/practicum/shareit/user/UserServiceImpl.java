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

    public UserDto updateUser(Long id, UserDto user) {
        if (userExists(id)) {
            if (user.getName() != null && !isNameValid(user)) {
                throw new ValidationException("Name неправильного формата!");
            }
            if (user.getEmail() != null && !isEmailValid(user)) {
                throw new ValidationException("Email неправильного формата!");
            }
            if (user.getEmail() != null && !isEmailUnique(user)) {
                throw new ConflictException("Такое имя почты уже существует!");
            }
            return users.updateUser(id, user);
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

    @Override
    public boolean userExists(Long id) {
        var user = users.getUser(id);
        return user.isPresent();
    }

    private void validateUser(UserDto user) {

        ValidationException err = null;
        if (!isEmailValid(user)) {
            err = new ValidationException("E-mail неправильного формата!");
        }
        if (!isNameValid(user)) {
            err = new ValidationException("Name неправильного формата!");
        }
        if (err != null) {
            throw err;
        }
    }

    private boolean isEmailValid(UserDto user) {
        final String emailPattern = "^(.+)@(\\S+)$";
        return !(user.getEmail() == null || user.getEmail().isBlank() || !Pattern.compile(emailPattern).matcher(user.getEmail()).matches());
    }

    private boolean isNameValid(UserDto user) {
        return !(user.getName() == null || user.getName().isBlank());
    }

    private boolean isEmailUnique(UserDto user) {
        return !(users.containsEmail(user.getEmail()));
    }

    private void checkIfUserFieldsAreUnique(UserDto user) {
        ConflictException err = null;
        if (!isEmailUnique(user)) {
            err = new ConflictException("Такое имя почты уже существует!");
        }
        if (err != null) {
            throw err;
        }
    }
}

