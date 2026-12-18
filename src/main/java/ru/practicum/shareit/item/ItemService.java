package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto saveItem(Long id, ItemDto item);

    ItemDto patchItem(ItemDto item, Long itemId, Long userId);

    ItemDto getItem(Long itemId, Long userId);

    List<ItemDto> getItems(Long userId);

    List<ItemDto> getItemsBySearch(String text, Long userId);

    boolean itemExists(Long id);


}
