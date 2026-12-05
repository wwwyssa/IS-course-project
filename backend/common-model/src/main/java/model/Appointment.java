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

import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.appointments}.
 */
@Entity
@Table(name = "appointments", schema = "public")
public class Appointment {
    /** Колонка {@code appointment_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id", nullable = false, updatable = false)
    private Integer appointmentId;

    /** Колонка {@code pet_id}; NOT NULL в БД. */
    @Column(name = "pet_id", nullable = false)
    private Integer petId;

    /** Колонка {@code staff_id}; NOT NULL в БД. */
    @Column(name = "staff_id", nullable = false)
    private Integer staffId;

    /** Колонка {@code service_id}; NOT NULL в БД. */
    @Column(name = "service_id", nullable = false)
    private Integer serviceId;

    /** Колонка {@code starts_at}; NOT NULL в БД. */
    @Column(name = "starts_at", nullable = false, columnDefinition = "timestamptz")
    private OffsetDateTime startsAt;

    /** Колонка {@code ends_at}; NOT NULL в БД. */
    @Column(name = "ends_at", nullable = false, columnDefinition = "timestamptz")
    private OffsetDateTime endsAt;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", referencedColumnName = "pet_id", nullable = false, insertable = false, updatable = false)
    private Pet pet;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", referencedColumnName = "user_id", nullable = false, insertable = false, updatable = false)
    private User staff;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", referencedColumnName = "service_id", nullable = false, insertable = false, updatable = false)
    private AdditionalService service;

    public Appointment() {
    }

    public Appointment(
            Integer appointmentId,
            Integer petId,
            Integer staffId,
            Integer serviceId,
            OffsetDateTime startsAt,
            OffsetDateTime endsAt
    ) {
        this.appointmentId = appointmentId;
        this.petId = petId;
        this.staffId = staffId;
        this.serviceId = serviceId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
        this.pet = null;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
        this.staff = null;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
        this.service = null;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(OffsetDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public OffsetDateTime getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(OffsetDateTime endsAt) {
        this.endsAt = endsAt;
    }

    public Pet getPet() {
        return pet;
    }

    public User getStaff() {
        return staff;
    }

    public AdditionalService getService() {
        return service;
    }
}
