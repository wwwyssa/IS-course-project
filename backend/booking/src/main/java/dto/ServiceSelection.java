package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ServiceSelection {
    @NotNull @Positive public Integer serviceId;
    @NotNull @Positive public Integer quantity = 1;
}
