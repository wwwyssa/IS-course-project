package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Входные данные MedicalCard; права и связанные записи проверяет сервис. */
public class MedicalCardRequest {
    @NotNull
    @Positive
    public Integer petId;

    public String allergies;
}
