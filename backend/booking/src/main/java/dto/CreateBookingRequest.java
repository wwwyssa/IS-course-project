package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class CreateBookingRequest extends BookingRequest {
    @NotNull @Size(max = 100) @Valid
    public List<@NotNull ServiceSelection> services = new ArrayList<>();
    @Size(max = 100) public String promoCode;
}
