package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/**
 * JPA-сущность таблицы {@code public.booking_services}.
 */
@Entity
@Table(name = "booking_services", schema = "public",
        uniqueConstraints = @UniqueConstraint(columnNames = {"booking_id", "service_id"}))
public class BookingServiceItem {
    /** Идентификатор строки услуги, формируется последовательностью PostgreSQL. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_service_id", nullable = false, updatable = false)
    private Integer bookingServiceId;

    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    /** Колонка {@code service_id}; NOT NULL в БД. */
    @Column(name = "service_id", nullable = false)
    private Integer serviceId;

    /** Колонка {@code quantity}; NOT NULL в БД. */
    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    /** Колонка {@code unit_price}; NOT NULL в БД. */
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "booking_id", nullable = false, insertable = false, updatable = false)
    private Booking booking;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", referencedColumnName = "service_id", nullable = false, insertable = false, updatable = false)
    private AdditionalService service;

    public BookingServiceItem() {
    }

    public BookingServiceItem(
            Integer bookingServiceId,
            Integer bookingId,
            Integer serviceId,
            int quantity,
            BigDecimal unitPrice
    ) {
        this.bookingServiceId = bookingServiceId;
        this.bookingId = bookingId;
        this.serviceId = serviceId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Integer getBookingServiceId() {
        return bookingServiceId;
    }

    public void setBookingServiceId(Integer bookingServiceId) {
        this.bookingServiceId = bookingServiceId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
        this.booking = null;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
        this.service = null;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Booking getBooking() {
        return booking;
    }

    public AdditionalService getService() {
        return service;
    }
}
