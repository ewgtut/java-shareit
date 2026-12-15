package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.ArrayList;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    private ItemService items;

    public ItemDto saveItem(ItemDto item) {
        return new ItemDto();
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
