package dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Входные данные RoomCategory; права и связанные записи проверяет сервис. */
public class RoomCategoryRequest {
    @NotBlank
    @Size(max = 100)
    public String name;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @DecimalMin("0")
    public BigDecimal pricePerDay;
}
