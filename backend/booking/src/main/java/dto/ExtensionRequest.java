package dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ExtensionRequest {
    @NotNull public LocalDate endDate;
}
