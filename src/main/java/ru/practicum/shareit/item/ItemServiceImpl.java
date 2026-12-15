package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NoSuchEntityException;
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
            return items.save(id, item);
        } else throw new NoSuchEntityException("Нет такого пользователя!");
    }

    public ItemDto patchItem(ItemDto item, Long userId) {
        return new ItemDto();
    }

    public ItemDto getItem(Long itemId) {
        return new ItemDto();
    }

    public List<ItemDto> getItems() {
        return new ArrayList<>();
    }

    public List<ItemDto> getItemsBySearch(String text) {
        return new ArrayList<>();
    }
}
