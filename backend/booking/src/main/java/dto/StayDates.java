package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class StayDates {
    @NotNull public LocalDate startDate;
    @NotNull public LocalDate endDate;

    @AssertTrue(message = "Дата выезда должна быть позже даты заезда")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || endDate.isAfter(startDate);
    }
}
