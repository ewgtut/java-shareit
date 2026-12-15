package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    List<ItemDto> getItems(Long userId);

    List<ItemDto> getItemsBySearch(String text);

    ItemDto save(Long id, ItemDto item);

    ItemDto updateItem(Long id, ItemDto item);

    Long getOwnerId(Long itemId);

    Optional<ItemDto> getItem(Long itemId);
}
