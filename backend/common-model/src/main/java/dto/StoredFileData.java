package dto;

import java.time.OffsetDateTime;

/** Данные StoredFile; связи представлены ID, без JPA-прокси. */
public class StoredFileData {
    public Integer fileId;
    public Integer cardId;
    public Integer reportId;
    public String type;
    public String bucket;
    public String s3ObjectKey;
    public String originalName;
    public Long sizeBytes;
    public OffsetDateTime createdAt;
}
