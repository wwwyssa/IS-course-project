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

import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.pet_activity_history}.
 */
@Entity
@Table(name = "pet_activity_history", schema = "public")
public class PetActivity {
    /** Колонка {@code activity_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activity_id", nullable = false, updatable = false)
    private Integer activityId;

    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    /** Колонка {@code location_id}; NOT NULL в БД. */
    @Column(name = "location_id", nullable = false)
    private Integer locationId;

    /** Колонка {@code recorded_by}; NOT NULL в БД. */
    @Column(name = "recorded_by", nullable = false)
    private Integer recordedBy;

    /** Колонка {@code activity_type}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, length = 30)
    private ActivityType activityType;

    /** Колонка {@code occurred_at}; NOT NULL в БД. */
    @Column(name = "occurred_at", nullable = false, columnDefinition = "timestamptz")
    private OffsetDateTime occurredAt;

    /** Колонка {@code notes}; NULL разрешён. */
    @Column(name = "notes", nullable = true, columnDefinition = "text")
    private String notes;

    /** Колонка {@code created_at}; NOT NULL в БД. */
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "booking_id", nullable = false, insertable = false, updatable = false)
    private Booking booking;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", referencedColumnName = "location_id", nullable = false, insertable = false, updatable = false)
    private PetLocation location;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", referencedColumnName = "user_id", nullable = false, insertable = false, updatable = false)
    private User author;

    public PetActivity() {
    }

    public PetActivity(
            Integer activityId,
            Integer bookingId,
            Integer locationId,
            Integer recordedBy,
            ActivityType activityType,
            OffsetDateTime occurredAt,
            String notes,
            OffsetDateTime createdAt
    ) {
        this.activityId = activityId;
        this.bookingId = bookingId;
        this.locationId = locationId;
        this.recordedBy = recordedBy;
        this.activityType = activityType;
        this.occurredAt = occurredAt;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
        this.booking = null;
    }

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(Integer locationId) {
        this.locationId = locationId;
        this.location = null;
    }

    public Integer getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(Integer recordedBy) {
        this.recordedBy = recordedBy;
        this.author = null;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(ActivityType activityType) {
        this.activityType = activityType;
    }

    public OffsetDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(OffsetDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Booking getBooking() {
        return booking;
    }

    public PetLocation getLocation() {
        return location;
    }

    public User getAuthor() {
        return author;
    }
}
