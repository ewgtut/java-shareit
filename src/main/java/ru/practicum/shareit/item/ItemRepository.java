package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemRepository {
    List<ItemDto> findAll();

    ItemDto save(Long id, ItemDto item);

    ItemDto updateItem(Long id, ItemDto item);

    Long getOwnerId(Long itemId);
}
