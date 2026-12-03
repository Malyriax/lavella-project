package com.lavella.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ErrorResponse {
    int status;
    String message;
    LocalDateTime timeStamp;

    public ErrorResponse() {
    }

    public ErrorResponse(int status, String message, LocalDateTime timeStamp) {
        this.status = status;
        this.message = message;
        this.timeStamp = timeStamp;
    }
}
