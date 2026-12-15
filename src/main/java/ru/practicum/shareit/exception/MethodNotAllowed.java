package ru.practicum.shareit.exception;

public class MethodNotAllowed extends RuntimeException {
    public MethodNotAllowed(String message) {
        super(message);
    }
}
