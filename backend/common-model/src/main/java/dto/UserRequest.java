package dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Входные данные User; права и связанные записи проверяет сервис. */
public class UserRequest {
    @NotBlank
    @Size(max = 255)
    public String fullName;

    @NotBlank
    @Size(max = 255)
    @Email
    public String email;

    @NotBlank
    @Size(max = 50)
    public String phone;
}
