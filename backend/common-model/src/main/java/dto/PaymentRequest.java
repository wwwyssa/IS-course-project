package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Входные данные Payment; права и связанные записи проверяет сервис. */
public class PaymentRequest {
    @NotNull
    @Positive
    public Integer bookingId;

    @NotBlank
    @Size(max = 255)
    public String idemKey;
}
