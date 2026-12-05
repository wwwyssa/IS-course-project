package model;

/** Значения сохраняются в PostgreSQL через {@link #name()}. */
public enum DocumentType {
    CONTRACT,
    ACT,
    RECEIPT
}
