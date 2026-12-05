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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.bookings}.
 */
@Entity
@Table(name = "bookings", schema = "public")
public class Booking {
    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id", nullable = false, updatable = false)
    private Integer bookingId;

    /** Колонка {@code pet_id}; NOT NULL в БД. */
    @Column(name = "pet_id", nullable = false)
    private Integer petId;

    /** Колонка {@code room_id}; NOT NULL в БД. */
    @Column(name = "room_id", nullable = false)
    private Integer roomId;

    /** Колонка {@code start_date}; NOT NULL в БД. */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Колонка {@code end_date}; NOT NULL в БД. */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** Колонка {@code status}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private BookingStatus status = BookingStatus.AWAITING_PAYMENT;

    /** Колонка {@code room_price_per_day}; NOT NULL в БД. */
    @Column(name = "room_price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal roomPricePerDay;

    /** Колонка {@code total_amount}; NOT NULL в БД. */
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Колонка {@code time_pay}; NOT NULL в БД. */
    @Column(name = "time_pay", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime timePay;

    /** Колонка {@code discount_percent}; NOT NULL в БД. */
    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", referencedColumnName = "pet_id", nullable = false, insertable = false, updatable = false)
    private Pet pet;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", referencedColumnName = "room_id", nullable = false, insertable = false, updatable = false)
    private Room room;

    public Booking() {
    }

    public Booking(
            Integer bookingId,
            Integer petId,
            Integer roomId,
            LocalDate startDate,
            LocalDate endDate,
            BookingStatus status,
            BigDecimal roomPricePerDay,
            BigDecimal totalAmount,
            OffsetDateTime timePay,
            BigDecimal discountPercent
    ) {
        this.bookingId = bookingId;
        this.petId = petId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.roomPricePerDay = roomPricePerDay;
        this.totalAmount = totalAmount;
        this.timePay = timePay;
        this.discountPercent = discountPercent;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
        this.pet = null;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
        this.room = null;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getRoomPricePerDay() {
        return roomPricePerDay;
    }

    public void setRoomPricePerDay(BigDecimal roomPricePerDay) {
        this.roomPricePerDay = roomPricePerDay;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public OffsetDateTime getTimePay() {
        return timePay;
    }

    public void setTimePay(OffsetDateTime timePay) {
        this.timePay = timePay;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public Pet getPet() {
        return pet;
    }

    public Room getRoom() {
        return room;
    }
}
