package dto;

import model.ActivityType;
import java.time.OffsetDateTime;

/** Данные PetActivity; связи представлены ID, без JPA-прокси. */
public class PetActivityData {
    public Integer activityId;
    public Integer bookingId;
    public Integer locationId;
    public Integer recordedBy;
    public ActivityType activityType;
    public OffsetDateTime occurredAt;
    public String notes;
    public OffsetDateTime createdAt;
}
