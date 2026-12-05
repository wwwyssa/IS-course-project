package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Входные данные Pet; права и связанные записи проверяет сервис. */
public class PetRequest {
    @NotNull
    @Positive
    public Integer ownerId;

    @NotBlank
    @Size(max = 100)
    public String name;

    @NotBlank
    @Size(max = 50)
    public String species;

    @Size(max = 100)
    public String breed;

    @Size(max = 8)
    @Pattern(regexp = "Male|Female")
    public String gender;

    public String characteristics;

    public LocalDate birthday;
}
