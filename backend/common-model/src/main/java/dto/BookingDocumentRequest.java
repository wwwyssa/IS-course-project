package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import model.DocumentType;

/** Входные данные BookingDocument; права и связанные записи проверяет сервис. */
public class BookingDocumentRequest {
    @NotNull
    @Positive
    public Integer bookingId;

    @Positive
    public Integer paymentId;

    @NotNull
    public DocumentType documentType;

    @NotBlank
    @Size(max = 100)
    public String documentNumber;

    public String originalName;

    @AssertTrue(message = "Для чека требуется платёж")
    public boolean isReceiptPaymentValid() {
        return documentType != DocumentType.RECEIPT || paymentId != null;
    }
}
