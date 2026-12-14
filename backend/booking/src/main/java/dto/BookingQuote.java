package dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingQuote(int roomId, LocalDate startDate, LocalDate endDate,
                           BigDecimal roomPricePerDay, BigDecimal discountPercent, BigDecimal totalAmount) {}
