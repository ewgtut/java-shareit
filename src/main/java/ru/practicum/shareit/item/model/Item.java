package ru.practicum.shareit.item.model;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.UserDto;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class Item {
    private Long id;

    @NotNull(message = "Имя не должно быть null")
    @NotBlank(message = "Имя не должно быть пустым!")
    private String name;

    @NotNull(message = "Описание не должно быть null")
    @NotBlank(message = "Описание не должно быть пустым!")
    private String description;
    private Boolean available;
    private UserDto owner;
    private ItemRequest request;
}