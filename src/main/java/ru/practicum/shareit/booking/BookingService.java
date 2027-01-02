package ru.practicum.shareit.booking;


import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

public interface BookingService {
    BookingDto create(BookingDto booking, Long userId);

    BookingDto approveOrReject(Long bookingId, Boolean approved, Long userId);

    BookingDto getBooking(Long bookingId, Long userId);

    List<BookingDto> getAllBookingsByUser(Long userId, BookingState state);

    List<BookingDto> getAllBookingsByOwner(Long userId, BookingState state);

    void checkIfBookingExists(Long bookingId);

    List<BookingDto> findByItemIdInAndStatusOrderByStartDesc(List<Long> itemId, BookingStatus status);

    boolean ifUserHasCompletedBooking(Long userId, Long itemId);
}
