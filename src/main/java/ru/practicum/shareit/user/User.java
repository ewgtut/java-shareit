package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class User {
    private Long id;

    @NotNull(message = "Имя не должно быть null")
    @NotBlank(message = "Имя не должно быть пустым!")
    private String name;

    @NotNull(message = "Email не должен быть null")
    @Email
    private String email;
}
