package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Входные данные Room; права и связанные записи проверяет сервис. */
public class RoomRequest {
    @NotNull
    @Positive
    public Integer categoryId;

    @NotBlank
    @Size(max = 20)
    public String roomNumber;

    @NotNull
    public Boolean isAvailable = true;
}
