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
        return users.findAll().stream().map(UserMapper::toUserDto).toList();
    }

    public UserDto saveUser(UserDto user) {
        validateUser(user);
        checkIfUserFieldsAreUnique(user);
        return UserMapper.toUserDto(users.save(UserMapper.toUser(user)));
    }

    public UserDto updateUser(Long id, UserDto user) {
        checkIfUserExists(id);
        if (user.getName() != null && !isNameValid(user)) {
            throw new ValidationException("Name неправильного формата!");
        }
        if (user.getEmail() != null && !isEmailValid(user)) {
            throw new ValidationException("Email неправильного формата!");
        }
        if (user.getEmail() != null && !isEmailUnique(user)) {
            throw new ConflictException("Такое имя почты уже существует!");
        }
        return UserMapper.toUserDto(users.updateUser(id, UserMapper.toUser(user)));

    }

    public UserDto getUser(Long userId) {
        checkIfUserExists(userId);
        return UserMapper.toUserDto(users.getUser(userId).get());

    }

    public void deleteUser(Long userId) {
        checkIfUserExists(userId);
        users.deleteUser(userId);

    }

    @Override
    public boolean userExists(Long id) {
        var user = users.getUser(id);
        return user.isPresent();
    }

    private void validateUser(UserDto user) {
        if (!isEmailValid(user)) {
            throw new ValidationException("E-mail неправильного формата!");
        }
        if (!isNameValid(user)) {
            throw new ValidationException("Name неправильного формата!");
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
        if (!isEmailUnique(user)) {
            throw new ConflictException("Такое имя почты уже существует!");
        }
    }

    public void checkIfUserExists(Long userId) {
        if (!userExists(userId))
            throw new NoSuchEntityException(String.format("Нет пользователя c id - %d !", userId));
    }

}

