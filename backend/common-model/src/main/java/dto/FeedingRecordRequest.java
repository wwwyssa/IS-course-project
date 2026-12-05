package dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** Входные данные FeedingRecord; права и связанные записи проверяет сервис. */
public class FeedingRecordRequest {
    @NotNull
    @Positive
    public Integer activityId;

    @NotBlank
    public String foodDescription;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @DecimalMin(value = "0", inclusive = false)
    public BigDecimal grams;
}
