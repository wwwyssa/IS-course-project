package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Входные данные BookingServiceItem; права и связанные записи проверяет сервис. */
public class BookingServiceItemRequest {
    @NotNull
    @Positive
    public Integer bookingId;

    @NotNull
    @Positive
    public Integer serviceId;

    @NotNull
    @Positive
    public Integer quantity = 1;
}
