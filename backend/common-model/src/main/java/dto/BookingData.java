package dto;

import java.math.BigDecimal;
import model.BookingStatus;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Данные Booking; связи представлены ID, без JPA-прокси. */
public class BookingData {
    public Integer bookingId;
    public Integer petId;
    public Integer roomId;
    public LocalDate startDate;
    public LocalDate endDate;
    public BookingStatus status;
    public BigDecimal roomPricePerDay;
    public BigDecimal totalAmount;
    public OffsetDateTime timePay;
    public BigDecimal discountPercent;
}
