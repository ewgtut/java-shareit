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
    public List<User> findAll() {
        return users.stream().toList();
    }

    @Override
    public User save(User user) {
        user.setId(getId());
        users.add(user);
        return user;
    }

    @Override
    public User updateUser(Long id, User newUser) {
        var oldUser = users.stream().filter((user) -> user.getId().equals(id)).findFirst().get();
        if (newUser.getName() != null) {
            oldUser.setName(newUser.getName());
        }
        if (newUser.getEmail() != null) {
            oldUser.setEmail(newUser.getEmail());
        }
        return oldUser;
    }

    @Override
    public Optional<User> getUser(Long id) {
        var user = users.stream().filter((u) -> Objects.equals(u.getId(), id)).findFirst();
        if (user.isPresent()) {
            return Optional.of(user.get());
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
        return users.stream().anyMatch((user) -> user.getName().equals(login));
    }

    @Override
    public boolean containsEmail(String email) {
        return users.stream().anyMatch((user) -> user.getEmail().equals(email));
    }

    private long getId() {
        long lastId = users.stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0);
        return lastId + 1;
    }
}
