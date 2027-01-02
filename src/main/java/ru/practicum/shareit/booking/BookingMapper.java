package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDetailedDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

public class BookingMapper {
    public static Booking toBooking(BookingDto booking, User owner, Item item) {
        var newBooking = new Booking();
        newBooking.setItem(item);
        newBooking.setBooker(owner);
        newBooking.setStart(booking.getStart());
        newBooking.setEnd(booking.getEnd());
        newBooking.setStatus(BookingStatus.WAITING);
        return newBooking;
    }

    public static BookingDto toBookingDto(Booking booking) {
        return new BookingDto(booking.getItem().getId(), booking.getStart(), booking.getEnd());
    }

    public static BookingDetailedDto toBookingDetailedDto(Booking booking) {
        var newBooking = new BookingDetailedDto();
        newBooking.setId(booking.getId());
        newBooking.setEnd(booking.getEnd());
        newBooking.setStart(booking.getStart());
        newBooking.setStatus(booking.getStatus());
        newBooking.setBooker(new BookingDetailedDto.BookerDto(booking.getBooker().getId()));
        newBooking.setItem(new BookingDetailedDto.ItemDto(booking.getItem().getId(), booking.getItem().getName()));
        return newBooking;
    }
}
