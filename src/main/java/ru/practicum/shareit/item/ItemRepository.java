package ru.practicum.shareit.item;

import ru.practicum.shareit.item.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    List<Item> getItems(Long userId);

    List<Item> getItemsBySearch(String text);

    Item save(Long id, Item item);

    Item updateItem(Long id, Item item);

    Optional<Item> getItem(Long itemId);

    boolean checkIfOwnerMatches(Long itemId, Long userId);
}
