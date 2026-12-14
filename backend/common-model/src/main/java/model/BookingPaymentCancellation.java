package model;

/** Синхронное событие в транзакции брони; null означает все закрытые брони. */
public record BookingPaymentCancellation(Integer bookingId) {}
