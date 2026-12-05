package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Входные данные DailyReport; права и связанные записи проверяет сервис. */
public class DailyReportRequest {
    @NotNull
    @Positive
    public Integer bookingId;

    @NotNull
    @Positive
    public Integer staffId;

    @NotBlank
    @Size(max = 100)
    public String actStatus;

    public String reportText;
}
