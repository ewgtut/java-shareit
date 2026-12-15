package ru.practicum.shareit.user;


import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final List<User> users = new ArrayList<>();

    @Override
    public List<UserDto> findAll() {
        return users.stream().map(UserMapper::toUserDto).toList();
    }

    @Override
    public UserDto save(UserDto user) {
        var newUser = UserMapper.toUser(user);
        newUser.setId(getId());
        users.add(newUser);
        return UserMapper.toUserDto(newUser);
    }

    @Override
    public UserDto updateUser(Long id, UserDto newUser) {
        var oldUser = users.stream().filter((user) -> user.getId().equals(id)).findFirst().get();
        if (newUser.getName() != null) {
            oldUser.setName(newUser.getName());
        }
        if (newUser.getEmail() != null) {
            oldUser.setEmail(newUser.getEmail());
        }
        return UserMapper.toUserDto(oldUser);
    }

    @Override
    public Optional<UserDto> getUser(Long id) {
        var user = users.stream().filter((u) -> Objects.equals(u.getId(), id)).findFirst();
        if (user.isPresent()) {
            return Optional.of(UserMapper.toUserDto(user.get()));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public void deleteUser(Long id) {
        users.removeIf((user) -> Objects.equals(user.getId(), id));
    }

    @Override
    public boolean containsName(String login) {
        return users.stream().filter((user) -> user.getName().equals(login)).findFirst().isPresent();
    }

    @Override
    public boolean containsEmail(String email) {
        return users.stream().filter((user) -> user.getEmail().equals(email)).findFirst().isPresent();
    }

    private long getId() {
        long lastId = users.stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0);
        return lastId + 1;
    }
}
