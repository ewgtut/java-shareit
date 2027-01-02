package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingDetailedDto;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public BookingDetailedDto create(@RequestBody BookingDto booking,
                                     @RequestHeader("X-Sharer-User-Id") Long userId) {
        return bookingService.create(booking, userId);
    }

    @PatchMapping("/{bookingId}")
    public BookingDetailedDto approveOrReject(@PathVariable Long bookingId,
                                              @RequestParam boolean approved,
                                              @RequestHeader("X-Sharer-User-Id") Long userId) {
        return bookingService.approveOrReject(bookingId, approved, userId);
    }

    @GetMapping("/{bookingId}")
    public BookingDetailedDto getBooking(@PathVariable Long bookingId,
                                         @RequestHeader("X-Sharer-User-Id") Long userId) {
        return bookingService.getBooking(bookingId, userId);
    }

    @GetMapping
    public List<BookingDetailedDto> getAllBookingsByUser(
            @RequestParam(defaultValue = "ALL") String state,
            @RequestHeader("X-Sharer-User-Id") Long userId) {
        return bookingService.getAllBookingsByUser(userId, BookingState.of(state));
    }

    @GetMapping("/owner")
    public List<BookingDetailedDto> getAllBookingsByOwner(
            @RequestParam(defaultValue = "ALL") String state,
            @RequestHeader("X-Sharer-User-Id") Long userId) {
        return bookingService.getAllBookingsByOwner(userId, BookingState.of(state));
    }

}
