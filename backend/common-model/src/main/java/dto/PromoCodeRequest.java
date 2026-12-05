package dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Locale;

/** Входные данные PromoCode; права и связанные записи проверяет сервис. */
public class PromoCodeRequest {
    @NotBlank
    @Size(max = 100)
    public String code;

    @NotNull
    @Digits(integer = 3, fraction = 2)
    @DecimalMin(value = "0", inclusive = false)
    @DecimalMax("100")
    public BigDecimal discountPercent;

    @NotNull
    public Boolean isActive = true;

    @AssertTrue(message = "Код должен быть в верхнем регистре без пробелов по краям")
    public boolean isCodeCanonical() {
        return code == null || code.equals(code.strip().toUpperCase(Locale.ROOT));
    }
}
