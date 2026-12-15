package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.MethodNotAllowed;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository items;
    private final UserService users;

    public ItemDto saveItem(Long id, ItemDto item) {
        if (users.userExists(id)) {
            validateItem(item);
            return items.save(id, item);
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    public ItemDto patchItem(ItemDto item, Long itemId, Long userId) {
        if (users.userExists(userId)) {
            if (items.getOwnerId(itemId).equals(userId)) {
                return items.updateItem(itemId, item);
            } else throw new MethodNotAllowed("Неправильный полоьзователь!");
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    public ItemDto getItem(Long itemId, Long userId) {
        if (users.userExists(userId)) {
            if (items.getItem(itemId).isPresent()) {
                return items.getItem(itemId).get();
            } else throw new NoSuchEntityException("Нет такого предмета!");
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    public List<ItemDto> getItems(Long userId) {
        if (users.userExists(userId)) {
            return items.getItems(userId);
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    public List<ItemDto> getItemsBySearch(String text, Long userId) {
        if (users.userExists(userId)) {
            if (text.isBlank()) {
                return new ArrayList<>();
            } else return items.getItemsBySearch(text.toUpperCase());
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    private void validateItem(ItemDto item) {
        ValidationException err = null;
        if (item.getAvailable() == null || item.getDescription() == null || item.getName() == null || item.getName().isBlank()) {
            err = new ValidationException("Нет данных о предмете!");
        }
        if (err != null) throw err;
    }
}
