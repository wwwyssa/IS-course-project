package dto;

import model.DocumentType;
import java.time.OffsetDateTime;

/** Данные BookingDocument; связи представлены ID, без JPA-прокси. */
public class BookingDocumentData {
    public Integer documentId;
    public Integer bookingId;
    public Integer paymentId;
    public DocumentType documentType;
    public String documentNumber;
    public OffsetDateTime issuedAt;
    public String mimeType;
    public String bucket;
    public String s3ObjectKey;
    public String originalName;
    public Long sizeBytes;
    public OffsetDateTime createdAt;
}
