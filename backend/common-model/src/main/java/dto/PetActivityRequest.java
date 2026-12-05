package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import model.ActivityType;
import java.time.OffsetDateTime;

/** Входные данные PetActivity; права и связанные записи проверяет сервис. */
public class PetActivityRequest {
    @NotNull
    @Positive
    public Integer bookingId;

    @NotNull
    @Positive
    public Integer locationId;

    @NotNull
    @Positive
    public Integer recordedBy;

    @NotNull
    public ActivityType activityType;

    @NotNull
    public OffsetDateTime occurredAt;

    public String notes;
}
