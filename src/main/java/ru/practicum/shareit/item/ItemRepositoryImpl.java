package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ItemRepositoryImpl implements ItemRepository {

    private final UserRepository users;

    private final List<Item> items = new ArrayList<>();

    @Override
    public List<ItemDto> findAll() {
        return items.stream().map((ItemMapper::toItemDto)).toList();
    }

    @Override
    public ItemDto save(Long id, ItemDto item) {
        var newItem = ItemMapper.toItem(item);
        var user = users.getUser(id).get();
        newItem.setId(getId());
        newItem.setOwner(user);
        items.add(newItem);
        return ItemMapper.toItemDto(newItem);
    }

    private long getId() {
        long lastId = items.stream()
                .mapToLong(Item::getId)
                .max()
                .orElse(0);
        return lastId + 1;
    }
}
