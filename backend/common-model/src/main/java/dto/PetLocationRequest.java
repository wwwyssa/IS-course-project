package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Входные данные PetLocation; права и связанные записи проверяет сервис. */
public class PetLocationRequest {
    @NotBlank
    @Size(max = 150)
    public String name;
}
