package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class BookingQuoteRequest extends StayDates {
    @NotNull @Positive public Integer roomId;
    @NotNull @Size(max = 100) @Valid
    public List<@NotNull ServiceSelection> services = new ArrayList<>();
    @Size(max = 100) public String promoCode;
}
