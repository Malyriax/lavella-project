package com.lavella.entity;

public enum OrderStatus {
    PENDING,
    IN_PROGRESS,
    READY,
    COMPLETED,
    CANCELED;

    public boolean canTransitionTo(OrderStatus nextStatus) {
        return switch (this) {
            case PENDING -> nextStatus == IN_PROGRESS || nextStatus == CANCELED;
            case IN_PROGRESS -> nextStatus == READY || nextStatus == CANCELED;
            case READY -> nextStatus == COMPLETED || nextStatus == CANCELED;
            case COMPLETED, CANCELED -> false;
        };
    }
}

