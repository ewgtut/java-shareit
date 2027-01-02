package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    @Override
    public List<UserDto> getAllUsers() {
        return users.findAll().stream().map(UserMapper::toUserDto).toList();
    }

    @Override
    public UserDto saveUser(UserDto user) {
        validateUser(user);
        return UserMapper.toUserDto(users.save(UserMapper.toUser(user)));
    }

    @Override
    public UserDto updateUser(Long id, UserDto user) {
        checkIfUserExists(id);
        var existingUser = UserMapper.toUserDto(users.findById(id).get());
        if (user.getName() != null && !isNameValid(user)) {
            throw new ValidationException("Name неправильного формата!");
        }
        if (user.getEmail() != null && !isEmailValid(user)) {
            throw new ValidationException("Email неправильного формата!");
        }

        if (user.getName() != null && !user.getName().isBlank()) {
            existingUser.setName(user.getName());
        }

        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            existingUser.setEmail(user.getEmail());
        }
        return UserMapper.toUserDto(users.save(UserMapper.toUser(existingUser)));
    }

    private void validateUser(UserDto user) {
        if (!isEmailValid(user)) {
            throw new ValidationException("E-mail неправильного формата!");
        }
        if (!isNameValid(user)) {
            throw new ValidationException("Name неправильного формата!");
        }
    }

    @Override
    public UserDto getUser(Long userId) {
        checkIfUserExists(userId);
        return UserMapper.toUserDto(users.findById(userId).get());
    }

    @Override
    public void deleteUser(Long userId) {
        checkIfUserExists(userId);
        users.deleteById(userId);
    }

    private boolean isEmailValid(UserDto user) {
        final String emailPattern = "^(.+)@(\\S+)$";
        return !(user.getEmail() == null || user.getEmail().isBlank() || !Pattern.compile(emailPattern).matcher(user.getEmail()).matches());
    }

    private boolean isNameValid(UserDto user) {
        return !(user.getName() == null || user.getName().isBlank());
    }

    public void checkIfUserExists(Long userId) {
        if (!users.existsById(userId))
            throw new NoSuchEntityException(String.format("Нет пользователя c id - %d !", userId));
    }

}
