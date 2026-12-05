package model;

/** Значения сохраняются в PostgreSQL через {@link #name()}. */
public enum PaymentStatus {
    CREATING,
    PENDING,
    CANCEL_REQUESTED,
    SUCCEEDED,
    FAILED,
    CANCELLED
}
