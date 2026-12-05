package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Входные данные StoredFile; права и связанные записи проверяет сервис. */
public class StoredFileRequest {
    @Positive
    public Integer cardId;

    @Positive
    public Integer reportId;

    @NotBlank
    @Size(max = 150)
    public String type;

    public String originalName;

    @AssertTrue(message = "Укажите либо карту животного, либо ежедневный отчёт")
    public boolean isOwnerValid() {
        return (cardId != null) != (reportId != null);
    }
}
