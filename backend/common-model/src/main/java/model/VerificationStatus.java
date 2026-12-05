package model;

/** Значения сохраняются в PostgreSQL через {@link #name()}. */
public enum VerificationStatus {
    PENDING,
    VERIFIED,
    REJECTED
}
