package dto;

import java.util.List;

public record BookingDetails(BookingData booking, List<BookingServiceItemData> services, List<PaymentData> payments) {}
