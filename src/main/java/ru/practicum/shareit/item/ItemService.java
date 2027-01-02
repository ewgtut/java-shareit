package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailedDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto saveItem(Long id, ItemDto item);

    ItemDto patchItem(ItemDto item, Long itemId, Long userId);

    ItemDetailedDto getItemWithOwnerCheck(Long itemId, Long userId);

    ItemDto getItem(Long id);

    List<ItemDetailedDto> getItems(Long userId);

    List<ItemDto> getItemsBySearch(String text, Long userId);

    boolean itemExists(Long id);

    void checkIfItemExists(Long itemId);

    void checkIfItemAvailable(Long itemId);

    CommentDto addComment(Long itemId, CommentDto comment, Long userId);
}
