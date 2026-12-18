package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.item.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ItemRepositoryImpl implements ItemRepository {

    private final List<Item> items = new ArrayList<>();

    @Override
    public List<Item> getItems(Long userId) {
        return items.stream().filter((item) -> userId.equals(item.getOwner().getId())).toList();
    }

    @Override
    public List<Item> getItemsBySearch(String text) {
        return items.stream().filter((item) -> ((item.getName().toUpperCase().contains(text)
                        || item.getDescription().toUpperCase().contains(text)) && item.getAvailable().equals(true)))
                .toList();
    }

    @Override
    public Item save(Long id, Item item) {
        item.setId(getId());
        items.add(item);
        return item;
    }

    @Override
    public Optional<Item> getItem(Long itemId) {
        var item = items.stream().filter((i) -> Objects.equals(i.getId(), itemId)).findFirst();
        if (item.isPresent()) {
            return Optional.of(item.get());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Item updateItem(Long id, Item newItem) {
        var oldItem = items.stream().filter((streamItem) -> streamItem.getId().equals(id)).findFirst().get();
        if (newItem.getName() != null && !newItem.getName().isBlank()) {
            oldItem.setName(newItem.getName());
        }
        if (newItem.getDescription() != null && !newItem.getDescription().isBlank()) {
            oldItem.setDescription(newItem.getDescription());
        }
        if (newItem.getAvailable() != null) {
            oldItem.setAvailable(newItem.getAvailable());
        }
        return oldItem;
    }

    @Override
    public boolean checkIfOwnerMatches(Long itemId, Long userId) {
        if (itemId == null || userId == null) {
            return false;
        }
        var item = getItem(itemId);
        if (item.isEmpty()) {
            return false;
        }
        var owner = item.get().getOwner();
        if (owner == null || owner.getId() == null) {
            return false;
        }
        return owner.getId().equals(userId);
    }

    private long getId() {
        long lastId = items.stream()
                .mapToLong(Item::getId)
                .max()
                .orElse(0);
        return lastId + 1;
    }
}
