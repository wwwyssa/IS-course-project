package model;

/** Значения сохраняются в PostgreSQL через {@link #name()}. */
public enum BookingStatus {
    AWAITING_PAYMENT,
    CONFIRMED,
    CHECKED_IN,
    COMPLETED,
    CANCELLED,
    EXPIRED
}
