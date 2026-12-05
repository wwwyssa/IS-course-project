package dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import model.PaymentStatus;

/** Данные Payment; связи представлены ID, без JPA-прокси. */
public class PaymentData {
    public Integer paymentId;
    public Integer bookingId;
    public BigDecimal amount;
    public String currency;
    public PaymentStatus status;
    public String idemKey;
    public String providerPaymentId;
    public OffsetDateTime createdAt;
    public OffsetDateTime paidAt;
}
