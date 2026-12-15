package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ItemRepositoryImpl implements ItemRepository {

    private final UserRepository users;

    private final List<Item> items = new ArrayList<>();

    @Override
    public List<ItemDto> getItems(Long userId) {
        return items.stream().filter((item) -> userId.equals(item.getOwner().getId())).map((ItemMapper::toItemDto)).toList();
    }

    @Override
    public List<ItemDto> getItemsBySearch(String text) {
        return items.stream().filter((item) -> ((item.getName().toUpperCase().contains(text)
                        || item.getDescription().toUpperCase().contains(text)) && item.getAvailable().equals(true)))
                .map(ItemMapper::toItemDto).toList();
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

    @Override
    public Optional<ItemDto> getItem(Long itemId) {
        var item = items.stream().filter((i) -> Objects.equals(i.getId(), itemId)).findFirst();
        if (item.isPresent()) {
            return Optional.of(ItemMapper.toItemDto(item.get()));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public ItemDto updateItem(Long id, ItemDto newItem) {
        var oldItem = items.stream().filter((streamItem) -> streamItem.getId().equals(id)).findFirst().get();
        if (newItem.getName() != null) {
            oldItem.setName(newItem.getName());
        }
        if (newItem.getDescription() != null) {
            oldItem.setDescription(newItem.getDescription());
        }
        if (newItem.getAvailable() != null) {
            oldItem.setAvailable(newItem.getAvailable());
        }
        return ItemMapper.toItemDto(oldItem);
    }

    public Long getOwnerId(Long itemId) {
        return items.stream().filter((item) -> item.getId().equals(itemId)).findFirst().get().getOwner().getId();
    }

    private long getId() {
        long lastId = items.stream()
                .mapToLong(Item::getId)
                .max()
                .orElse(0);
        return lastId + 1;
    }
}
