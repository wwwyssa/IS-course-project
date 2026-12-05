package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.payments}.
 */
@Entity
@Table(name = "payments", schema = "public",
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"payment_id", "booking_id"})
        })
public class Payment {
    /** Колонка {@code payment_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id", nullable = false, updatable = false)
    private Integer paymentId;

    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    /** Колонка {@code amount}; NOT NULL в БД. */
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /** Колонка {@code currency}; NOT NULL в БД. */
    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "bpchar(3)")
    private String currency = "RUB";

    /** Колонка {@code status}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private PaymentStatus status = PaymentStatus.CREATING;

    /** Колонка {@code idem_key}; NOT NULL в БД. */
    @Column(name = "idem_key", nullable = false, unique = true, length = 255)
    private String idemKey;

    /** Колонка {@code provider_payment_id}; NULL разрешён. */
    @Column(name = "provider_payment_id", nullable = true, unique = true, length = 255)
    private String providerPaymentId;

    /** Колонка {@code created_at}; NOT NULL в БД. */
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    /** Колонка {@code paid_at}; NULL разрешён. */
    @Column(name = "paid_at", nullable = true, columnDefinition = "timestamptz")
    private OffsetDateTime paidAt;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "booking_id", nullable = false, insertable = false, updatable = false)
    private Booking booking;

    public Payment() {
    }

    public Payment(
            Integer paymentId,
            Integer bookingId,
            BigDecimal amount,
            String currency,
            PaymentStatus status,
            String idemKey,
            String providerPaymentId,
            OffsetDateTime createdAt,
            OffsetDateTime paidAt
    ) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.idemKey = idemKey;
        this.providerPaymentId = providerPaymentId;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
    }

    public Integer getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
        this.booking = null;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getIdemKey() {
        return idemKey;
    }

    public void setIdemKey(String idemKey) {
        this.idemKey = idemKey;
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(OffsetDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public Booking getBooking() {
        return booking;
    }
}
