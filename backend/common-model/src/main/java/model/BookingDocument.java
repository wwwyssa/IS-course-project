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

import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.booking_documents}.
 */
@Entity
@Table(name = "booking_documents", schema = "public",
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"document_type", "document_number"}),
        @UniqueConstraint(columnNames = {"bucket", "s3_object_key"})
        })
public class BookingDocument {
    /** Колонка {@code document_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id", nullable = false, updatable = false)
    private Integer documentId;

    /** Колонка {@code booking_id}; NOT NULL в БД. */
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    /** Колонка {@code payment_id}; NULL разрешён. */
    @Column(name = "payment_id", nullable = true)
    private Integer paymentId;

    /** Колонка {@code document_type}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 10)
    private DocumentType documentType;

    /** Колонка {@code document_number}; NOT NULL в БД. */
    @Column(name = "document_number", nullable = false, length = 100)
    private String documentNumber;

    /** Колонка {@code issued_at}; NOT NULL в БД. */
    @Column(name = "issued_at", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime issuedAt;

    /** Колонка {@code mime_type}; NOT NULL в БД. */
    @Column(name = "mime_type", nullable = false, length = 150)
    private String mimeType = "application/pdf";

    /** Колонка {@code bucket}; NOT NULL в БД. */
    @Column(name = "bucket", nullable = false, length = 128)
    private String bucket = "sanatorium-private";

    /** Колонка {@code s3_object_key}; NOT NULL в БД. */
    @Column(name = "s3_object_key", nullable = false, columnDefinition = "text")
    private String s3ObjectKey;

    /** Колонка {@code original_name}; NULL разрешён. */
    @Column(name = "original_name", nullable = true, columnDefinition = "text")
    private String originalName;

    /** Колонка {@code size_bytes}; NULL разрешён. */
    @Column(name = "size_bytes", nullable = true)
    private Long sizeBytes;

    /** Колонка {@code created_at}; NOT NULL в БД. */
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz", updatable = false, insertable = false)
    private OffsetDateTime createdAt;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "booking_id", nullable = false, insertable = false, updatable = false)
    private Booking booking;

    /** Платёж по PK; соответствие bookingId проверяет составной FK в БД. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "payment_id", referencedColumnName = "payment_id", insertable = false, updatable = false)
    private Payment payment;

    public BookingDocument() {
    }

    public BookingDocument(
            Integer documentId,
            Integer bookingId,
            Integer paymentId,
            DocumentType documentType,
            String documentNumber,
            OffsetDateTime issuedAt,
            String mimeType,
            String bucket,
            String s3ObjectKey,
            String originalName,
            Long sizeBytes,
            OffsetDateTime createdAt
    ) {
        this.documentId = documentId;
        this.bookingId = bookingId;
        this.paymentId = paymentId;
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.issuedAt = issuedAt;
        this.mimeType = mimeType;
        this.bucket = bucket;
        this.s3ObjectKey = s3ObjectKey;
        this.originalName = originalName;
        this.sizeBytes = sizeBytes;
        this.createdAt = createdAt;
    }

    public Integer getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
        this.booking = null;
    }

    public Integer getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
        this.payment = null;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public OffsetDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(OffsetDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getS3ObjectKey() {
        return s3ObjectKey;
    }

    public void setS3ObjectKey(String s3ObjectKey) {
        this.s3ObjectKey = s3ObjectKey;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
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

    public Payment getPayment() {
        return payment;
    }
}
