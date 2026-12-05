package dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

/** Входные данные VetProfile; права и связанные записи проверяет сервис. */
public class VetProfileRequest {
    @NotNull
    @Positive
    public Integer userId;

    @NotBlank
    public String specialization;

    @NotNull
    @PositiveOrZero
    public Integer experienceYears = 0;

    public String biography;

    @Digits(integer = 1, fraction = 2)
    @DecimalMin("0")
    @DecimalMax("5")
    public BigDecimal rating;

    @NotNull
    public Boolean isActive = true;
}
