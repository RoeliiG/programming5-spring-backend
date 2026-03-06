package be.kdg.realestate.presentation.dto;

import java.time.LocalDateTime;

public record ErrorDto(int status, String message, String errorCode, LocalDateTime timestamp) {
    public ErrorDto(int status, String message, String errorCode) {
        this(status, message, errorCode, LocalDateTime.now());
    }
}
