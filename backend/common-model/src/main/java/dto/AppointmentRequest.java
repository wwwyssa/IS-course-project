package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.OffsetDateTime;

/** Входные данные Appointment; права и связанные записи проверяет сервис. */
public class AppointmentRequest {
    @NotNull
    @Positive
    public Integer petId;

    @NotNull
    @Positive
    public Integer staffId;

    @NotNull
    @Positive
    public Integer serviceId;

    @NotNull
    public OffsetDateTime startsAt;

    @NotNull
    public OffsetDateTime endsAt;

    @AssertTrue(message = "Конец приёма должен быть позже начала")
    public boolean isTimeRangeValid() {
        return endsAt == null || startsAt == null || endsAt.isAfter(startsAt);
    }
}
