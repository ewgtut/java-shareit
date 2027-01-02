package ru.practicum.shareit.booking;


import ru.practicum.shareit.booking.dto.BookingDetailedDto;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

public interface BookingService {
    BookingDetailedDto create(BookingDto booking, Long userId);

    BookingDetailedDto approveOrReject(Long bookingId, Boolean approved, Long userId);

    BookingDetailedDto getBooking(Long bookingId, Long userId);

    List<BookingDetailedDto> getAllBookingsByUser(Long userId, BookingState state);

    List<BookingDetailedDto> getAllBookingsByOwner(Long userId, BookingState state);

    void checkIfBookingExists(Long bookingId);

    List<BookingDto> findByItemIdInAndStatusOrderByStartDesc(List<Long> itemId, BookingStatus status);

    boolean ifUserHasCompletedBooking(Long userId, Long itemId);
}
