package ru.practicum.shareit.user;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.validation.NullOrNotBlank;

@Data
@AllArgsConstructor
public class UserDto {
    private Long id;
    @NullOrNotBlank
    private String name;
    @Email
    private String email;
}

