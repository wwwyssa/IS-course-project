package model;

/** Значения сохраняются в PostgreSQL через {@link #name()}. */
public enum UserRole {
    OWNER,
    VET,
    STAFF,
    ADMIN
}
