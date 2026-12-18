package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

public interface ItemRequestRepository {
    List<ItemRequest> findAll();

    ItemRequestDto save(ItemRequest request);
}
