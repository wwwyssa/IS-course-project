package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

/** Входные данные Booking; права и связанные записи проверяет сервис. */
public class BookingRequest {
    @NotNull
    @Positive
    public Integer petId;

    @NotNull
    @Positive
    public Integer roomId;

    @NotNull
    public LocalDate startDate;

    @NotNull
    public LocalDate endDate;

    @AssertTrue(message = "Дата выезда должна быть позже даты заезда")
    public boolean isDateRangeValid() {
        return endDate == null || startDate == null || endDate.isAfter(startDate);
    }
}
