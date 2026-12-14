package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ApplyPromoRequest {
    @NotBlank @Size(max = 100) public String code;
}
