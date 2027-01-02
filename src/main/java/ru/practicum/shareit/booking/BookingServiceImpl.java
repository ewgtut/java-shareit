package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingDetailedDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.exception.MethodNotAllowed;
import ru.practicum.shareit.exception.NoSuchEntityException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookings;
    private ItemService itemService;
    private final UserService userService;

    @Autowired
    public void setItemService(@Lazy ItemService itemService) {
        this.itemService = itemService;
    }

    @Override
    public BookingDetailedDto create(BookingDto booking, Long userId) {
        userService.checkIfUserExists(userId);
        itemService.checkIfItemExists(booking.getItemId());
        itemService.checkIfItemAvailable(booking.getItemId());
        return BookingMapper.toBookingDetailedDto(bookings.save(BookingMapper.toBooking(booking,
                UserMapper.toUser(userService.getUser(userId)),
                ItemMapper.toItem(itemService.getItem(booking.getItemId())))));
    }

    @Override
    public BookingDetailedDto getBooking(Long bookingId, Long userId) {
        checkIfBookingExists(bookingId);
        userService.checkIfUserExists(userId);
        return BookingMapper.toBookingDetailedDto(bookings.findById(bookingId).get());
    }

    @Override
    public BookingDetailedDto approveOrReject(Long bookingId, Boolean approved, Long userId) {
        checkIfBookingExists(bookingId);
        var booking = bookings.findById(bookingId).get();
        if (!Objects.equals(booking.getItem().getOwner().getId(), userId)) {
            throw new ValidationException("Неправильный полоьзователь!");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new ValidationException(String.format("Неверный статус аренды - %s", booking.getStatus().toString()));
        }
        userService.checkIfUserExists(userId);
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.toBookingDetailedDto(bookings.save(booking));
    }

    @Override
    public List<BookingDetailedDto> getAllBookingsByUser(Long userId, BookingState state) {
        LocalDateTime presentTime = LocalDateTime.now();
        userService.checkIfUserExists(userId);
        switch (state) {
            case BookingState.ALL:
                return bookings.findByBookerIdOrderByStartDesc(userId)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.CURRENT:
                return bookings.findByBookerIdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(userId,
                        presentTime, presentTime).stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.PAST:
                return bookings.findByBookerIdAndEndIsBeforeOrderByStartDesc(userId, presentTime)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.FUTURE:
                return bookings.findByBookerIdAndStartIsAfterOrderByStartDesc(userId, presentTime)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.WAITING:
                return bookings.findByBookerIdAndStatusOrderByStartDesc(userId, BookingStatus.WAITING)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.REJECTED:
                return bookings.findByBookerIdAndStatusOrderByStartDesc(userId, BookingStatus.REJECTED)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            default:
                return new ArrayList<BookingDetailedDto>();
        }
    }

    public List<BookingDetailedDto> getAllBookingsByOwner(Long userId, BookingState state) {
        LocalDateTime presentTime = LocalDateTime.now();
        userService.checkIfUserExists(userId);
        switch (state) {
            case BookingState.ALL:
                return bookings.findByItemOwnerIdOrderByStartDesc(userId)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.CURRENT:
                return bookings.findByItemOwnerIdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(userId,
                        presentTime, presentTime).stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.PAST:
                return bookings.findByItemOwnerIdAndEndIsBeforeOrderByStartDesc(userId, presentTime)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.FUTURE:
                return bookings.findByItemOwnerIdAndStartIsAfterOrderByStartDesc(userId, presentTime)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.WAITING:
                return bookings.findByItemOwnerIdAndStatusOrderByStartDesc(userId, BookingStatus.WAITING)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            case BookingState.REJECTED:
                return bookings.findByItemOwnerIdAndStatusOrderByStartDesc(userId, BookingStatus.REJECTED)
                        .stream().map(BookingMapper::toBookingDetailedDto).toList();
            default:
                return new ArrayList<BookingDetailedDto>();
        }
    }

    @Override
    public void checkIfBookingExists(Long bookingId) {
        if (!bookings.existsById(bookingId))
            throw new NoSuchEntityException(String.format("Нет аренды c id - %d !", bookingId));
    }

    @Override
    public List<BookingDto> findByItemIdInAndStatusOrderByStartDesc(List<Long> itemId, BookingStatus status) {
        return bookings.findByItemIdInAndStatusOrderByStartDesc(itemId, status).stream().map(BookingMapper::toBookingDto)
                .toList();
    }

    @Override
    public boolean ifUserHasCompletedBooking(Long userId, Long itemId) {
        return bookings.existsByItemIdAndBookerIdAndStatusAndEndIsLessThanEqual(itemId, userId,
                BookingStatus.APPROVED, LocalDateTime.now());
    }

}
