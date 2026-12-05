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

import java.time.OffsetDateTime;

/**
 * JPA-сущность таблицы {@code public.files}.
 */
@Entity
@Table(name = "files", schema = "public",
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"bucket", "s3_object_key"})
        })
public class StoredFile {
    /** Колонка {@code file_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id", nullable = false, updatable = false)
    private Integer fileId;

    /** Колонка {@code card_id}; NULL разрешён. */
    @Column(name = "card_id", nullable = true)
    private Integer cardId;

    /** Колонка {@code report_id}; NULL разрешён. */
    @Column(name = "report_id", nullable = true)
    private Integer reportId;

    /** Колонка {@code type}; NOT NULL в БД. */
    @Column(name = "type", nullable = false, length = 150)
    private String type;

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
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "card_id", referencedColumnName = "card_id", nullable = true, insertable = false, updatable = false)
    private MedicalCard card;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "report_id", referencedColumnName = "report_id", nullable = true, insertable = false, updatable = false)
    private DailyReport report;

    public StoredFile() {
    }

    public StoredFile(
            Integer fileId,
            Integer cardId,
            Integer reportId,
            String type,
            String bucket,
            String s3ObjectKey,
            String originalName,
            Long sizeBytes,
            OffsetDateTime createdAt
    ) {
        this.fileId = fileId;
        this.cardId = cardId;
        this.reportId = reportId;
        this.type = type;
        this.bucket = bucket;
        this.s3ObjectKey = s3ObjectKey;
        this.originalName = originalName;
        this.sizeBytes = sizeBytes;
        this.createdAt = createdAt;
    }

    public Integer getFileId() {
        return fileId;
    }

    public void setFileId(Integer fileId) {
        this.fileId = fileId;
    }

    public Integer getCardId() {
        return cardId;
    }

    public void setCardId(Integer cardId) {
        this.cardId = cardId;
        this.card = null;
    }

    public Integer getReportId() {
        return reportId;
    }

    public void setReportId(Integer reportId) {
        this.reportId = reportId;
        this.report = null;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public MedicalCard getCard() {
        return card;
    }

    public DailyReport getReport() {
        return report;
    }
}
