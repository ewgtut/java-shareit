package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.exception.MethodNotAllowed;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailedDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository items;
    private final UserService users;
    private final CommentRepository comments;
    private final BookingService bookings;

    public ItemDto saveItem(Long id, ItemDto item) {
        users.checkIfUserExists(id);
        validateItem(item);
        var modelItem = ItemMapper.toItem(item);
        modelItem.setOwner(UserMapper.toUser(users.getUser(id)));
        return ItemMapper.toItemDto(items.save(modelItem));
    }

    public ItemDto patchItem(ItemDto item, Long itemId, Long userId) {
        users.checkIfUserExists(userId);
        if (itemExists(itemId)) {
            if (items.checkIfOwnerMatches(itemId, userId)) {
                var existingItem = getItemWithOwnerCheck(itemId, userId);
                if (item.getName() != null && !item.getName().isBlank()) {
                    existingItem.setName(item.getName());
                }
                if (item.getDescription() != null && !item.getDescription().isBlank()) {
                    existingItem.setDescription(item.getDescription());
                }
                if (item.getAvailable() != null) {
                    existingItem.setAvailable(item.getAvailable());
                }
                return ItemMapper.toItemDto(items.save(ItemMapper.toItem(item)));
            } else throw new MethodNotAllowed("Неправильный полоьзователь!");
        } else throw new NoSuchEntityException("Нет такого предмета!");
    }

    public ItemDetailedDto getItemWithOwnerCheck(Long itemId, Long userId) {
        users.checkIfUserExists(userId);

        if (!itemExists(itemId)) {
            throw new NoSuchEntityException("Нет такого предмета!");
        }
        var item = ItemMapper.toItemDetailsDto(items.findById(itemId).get());
        item.setComments(comments.findByItemIdOrderByCreatedDesc(item.getId())
                .stream()
                .map(CommentMapper::toCommentDto)
                .toList());
        return item;
    }

    public List<ItemDetailedDto> getItems(Long userId) {
        users.checkIfUserExists(userId);
        var itemsList = items.findByOwnerIdOrderByIdAsc(userId);
        var commentsList = comments.findByItemIdInOrderByCreatedDesc(itemsList.stream().map(Item::getId).toList());
        var newItemList = itemsList.stream().map(item -> {
            var newItem = ItemMapper.toItemDetailsDto(item);
            newItem.setComments(commentsList.stream().filter(comment -> {
                return comment.getItem().getId().equals(item.getId());
            }).map(CommentMapper::toCommentDto).toList());
            return newItem;
        }).toList();

        var bookingsList = bookings.findByItemIdInAndStatusOrderByStartDesc(newItemList.stream()
                .map(ItemDetailedDto::getId).toList(), BookingStatus.APPROVED);
        newItemList.stream().forEach(i -> {
            i.setLastBooking(bookingsList.stream()
                    .filter(booking -> booking.getItemId().equals(i.getId()))
                    .min(Comparator.comparing(BookingDto::getStart)).orElse(null));
            i.setLastBooking(bookingsList.stream()
                    .filter(booking -> booking.getItemId().equals(i.getId()))
                    .max(Comparator.comparing(BookingDto::getStart)).orElse(null));
        });
        return newItemList;
    }

    public List<ItemDto> getItemsBySearch(String text, Long userId) {
        users.checkIfUserExists(userId);
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        } else
            return items.getItemsBySearchOrderByIdAsc(text.toUpperCase()).stream().map(ItemMapper::toItemDto).toList();
    }

    private void validateItem(ItemDto item) {
        ValidationException err = null;
        if (item.getAvailable() == null || item.getDescription() == null
                || item.getName() == null || item.getName().isBlank() || item.getDescription().isBlank()) {
            err = new ValidationException("Нет данных о предмете!");
        }
        if (err != null) throw err;
    }

    @Override
    public boolean itemExists(Long id) {
        var item = items.findById(id);
        return item.isPresent();
    }

    @Override
    public void checkIfItemExists(Long itemId) {
        if (!itemExists(itemId))
            throw new NoSuchEntityException(String.format("Нет предмета c id - %d !", itemId));
    }

    @Override
    public void checkIfItemAvailable(Long itemId) {
        if (!items.findById(itemId).get().getAvailable())
            throw new ValidationException(String.format("Предмет с id - %d не доступен!", itemId));
    }

    @Override
    public ItemDto getItem(Long itemId) {
        if (itemExists(itemId)) {
            return ItemMapper.toItemDto(items.findById(itemId).get());
        } else throw new NoSuchEntityException("Нет такого предмета!");
    }

    @Override
    public CommentDto addComment(Long itemId, CommentDto comment, Long userId) {
        if (comment == null || comment.getText() == null || comment.getText().isBlank()) {
            throw new ValidationException("Неправильный комментарий!");
        }
        users.checkIfUserExists(userId);
        checkIfItemExists(itemId);
        if (!bookings.ifUserHasCompletedBooking(userId, itemId)) {
            throw new ValidationException(String.format("Нет подходящей аренды для пользователя %d и предмета %d",
                    userId, itemId));
        }
        Comment newComment = CommentMapper.toComment(comment, ItemMapper.toItem(getItem(itemId)),
                UserMapper.toUser(users.getUser(userId)));
        return CommentMapper.toCommentDto(comments.save(newComment));
    }

}
