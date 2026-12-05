package dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Данные DailyReport; связи представлены ID, без JPA-прокси. */
public class DailyReportData {
    public Integer reportId;
    public Integer bookingId;
    public Integer staffId;
    public String actStatus;
    public String reportText;
    public LocalDate reportDate;
    public OffsetDateTime createdAt;
}
