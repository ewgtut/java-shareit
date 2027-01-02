package ru.practicum.shareit.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByOwnerIdOrderByIdAsc(Long ownerId);

    default boolean checkIfOwnerMatches(Long itemId, Long userId) {
        return findById(itemId).get().getOwner().getId().equals(userId);
    }

    @Query("select i from Item i "
            + "where (upper(i.name) like upper(concat('%', ?1, '%')) "
            + "or upper(i.description) like upper(concat('%', ?1, '%'))) "
            + "and i.available = true  "
            + "order by i.id asc")
    List<Item> getItemsBySearchOrderByIdAsc(String text);
}