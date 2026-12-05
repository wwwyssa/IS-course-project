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

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.daily_reports}.
 */
@Entity
@Table(name = "daily_reports", schema = "public")
public class DailyReport {
    /** Колонка {@code report_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id", nullable = false, updatable = false)
    private Integer reportId;

    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    /** Колонка {@code staff_id}; NOT NULL в БД. */
    @Column(name = "staff_id", nullable = false)
    private Integer staffId;

    /** Колонка {@code act_status}; NOT NULL в БД. */
    @Column(name = "act_status", nullable = false, length = 100)
    private String actStatus;

    /** Колонка {@code report_text}; NULL разрешён. */
    @Column(name = "report_text", nullable = true, columnDefinition = "text")
    private String reportText;

    /** Колонка {@code report_date}; NOT NULL в БД. */
    @Column(name = "report_date", nullable = false, updatable = false, insertable = false)
    private LocalDate reportDate;

    /** Колонка {@code created_at}; NOT NULL в БД. */
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "booking_id", nullable = false, insertable = false, updatable = false)
    private Booking booking;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", referencedColumnName = "user_id", nullable = false, insertable = false, updatable = false)
    private User staff;

    public DailyReport() {
    }

    public DailyReport(
            Integer reportId,
            Integer bookingId,
            Integer staffId,
            String actStatus,
            String reportText,
            LocalDate reportDate,
            OffsetDateTime createdAt
    ) {
        this.reportId = reportId;
        this.bookingId = bookingId;
        this.staffId = staffId;
        this.actStatus = actStatus;
        this.reportText = reportText;
        this.reportDate = reportDate;
        this.createdAt = createdAt;
    }

    public Integer getReportId() {
        return reportId;
    }

    public void setReportId(Integer reportId) {
        this.reportId = reportId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
        this.booking = null;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
        this.staff = null;
    }

    public String getActStatus() {
        return actStatus;
    }

    public void setActStatus(String actStatus) {
        this.actStatus = actStatus;
    }

    public String getReportText() {
        return reportText;
    }

    public void setReportText(String reportText) {
        this.reportText = reportText;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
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

    public User getStaff() {
        return staff;
    }
}
