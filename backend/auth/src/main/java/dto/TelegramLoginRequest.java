package dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Map;

public class TelegramLoginRequest {
    @NotEmpty
    @Size(max = 16)
    public Map<String, String> telegram;

    @Email
    @Size(max = 255)
    public String email;

    @Size(max = 50)
    public String phone;
}
