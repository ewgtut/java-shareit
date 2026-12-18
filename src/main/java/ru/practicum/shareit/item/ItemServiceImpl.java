package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.MethodNotAllowed;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository items;
    private final UserService users;

    public ItemDto saveItem(Long id, ItemDto item) {
        users.checkIfUserExists(id);
        validateItem(item);
        var modelItem = ItemMapper.toItem(item);
        modelItem.setOwner(UserMapper.toUser(users.getUser(id)));
        return ItemMapper.toItemDto(items.save(id, modelItem));
    }

    public ItemDto patchItem(ItemDto item, Long itemId, Long userId) {
        users.checkIfUserExists(userId);
        if (itemExists(itemId)) {
            if (items.checkIfOwnerMatches(itemId, userId)) {
                return ItemMapper.toItemDto(items.updateItem(itemId, ItemMapper.toItem(item)));
            } else throw new MethodNotAllowed("Неправильный полоьзователь!");
        } else throw new NoSuchEntityException("Нет такого предмета!");
    }

    public ItemDto getItem(Long itemId, Long userId) {
        users.checkIfUserExists(userId);
        if (items.getItem(itemId).isPresent()) {
            return ItemMapper.toItemDto(items.getItem(itemId).get());
        } else throw new NoSuchEntityException("Нет такого предмета!");
    }

    public List<ItemDto> getItems(Long userId) {
        users.checkIfUserExists(userId);
        return items.getItems(userId).stream().map(ItemMapper::toItemDto).toList();
    }

    public List<ItemDto> getItemsBySearch(String text, Long userId) {
        users.checkIfUserExists(userId);
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        } else return items.getItemsBySearch(text.toUpperCase()).stream().map(ItemMapper::toItemDto).toList();
    }

    private void validateItem(ItemDto item) {
        ValidationException err = null;
        if (item.getAvailable() == null || item.getDescription() == null
                || item.getName() == null || item.getName().isBlank() || item.getDescription().isBlank()) {
            err = new ValidationException("Нет данных о предмете!");
        }
        if (err != null) throw err;
    }


    @Override
    public boolean itemExists(Long id) {
        var item = items.getItem(id);
        return item.isPresent();
    }


}
