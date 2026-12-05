package dto;

import java.time.OffsetDateTime;

/** Данные Appointment; связи представлены ID, без JPA-прокси. */
public class AppointmentData {
    public Integer appointmentId;
    public Integer petId;
    public Integer staffId;
    public Integer serviceId;
    public OffsetDateTime startsAt;
    public OffsetDateTime endsAt;
}
