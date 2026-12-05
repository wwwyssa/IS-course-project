package dto;

import java.math.BigDecimal;

/** Данные BookingServiceItem; связи представлены ID, без JPA-прокси. */
public class BookingServiceItemData {
    public Integer bookingServiceId;
    public Integer bookingId;
    public Integer serviceId;
    public int quantity;
    public BigDecimal unitPrice;
}
