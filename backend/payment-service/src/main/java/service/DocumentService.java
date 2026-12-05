package service;

import dto.BookingDocumentData;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import mapper.EntityMapper;
import model.Booking;
import model.BookingDocument;
import model.DocumentType;
import model.PaymentStatus;
import model.User;
import model.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.DocumentRepository;
import storage.ObjectStorage;
import storage.TransactionalObjectWriter;

/** Хранит готовые PDF; генерация договора/акта/чека относится к отдельной операции. */
@Service
@Transactional(readOnly = true)
public class DocumentService {
    private final DocumentRepository repository;
    private final ObjectStorage storage;
    private final TransactionalObjectWriter writer;

    public DocumentService(DocumentRepository repository, ObjectStorage storage, TransactionalObjectWriter writer) {
        this.repository = repository;
        this.storage = storage;
        this.writer = writer;
    }

    @Transactional
    public BookingDocumentData upload(int actorId, int bookingId, Integer paymentId, DocumentType type,
                                      String number, String filename, byte[] content) {
        User actor = actor(actorId);
        if (!isStaff(actor)) { throw new SecurityException("Only staff may store booking documents"); }
        booking(bookingId);
        if (type == null || number == null || number.isBlank() || number.length() > 100) {
            throw new IllegalArgumentException("Document type and number (1..100 characters) are required");
        }
        if (type == DocumentType.RECEIPT && paymentId == null) {
            throw new IllegalArgumentException("A receipt must reference a successful payment");
        }
        if (paymentId != null) {
            if (paymentId <= 0) { throw new IllegalArgumentException("Payment ID must be positive"); }
            var payment = repository.findPayment(paymentId).orElseThrow(() -> new NoSuchElementException("Payment not found"));
            if (!payment.getBookingId().equals(bookingId)) {
                throw new IllegalArgumentException("Payment belongs to another booking");
            }
            if (type == DocumentType.RECEIPT && payment.getStatus() != PaymentStatus.SUCCEEDED) {
                throw new IllegalArgumentException("A receipt requires a successful payment");
            }
        }
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")
                || content == null || content.length < 5 || content.length > 10 * 1024 * 1024
                || !new String(content, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
            throw new IllegalArgumentException("A PDF document up to 10 MiB is required");
        }
        var object = writer.put("booking-documents/" + bookingId + "/" + UUID.randomUUID() + ".pdf", content, "application/pdf");
        var document = new BookingDocument(null, bookingId, paymentId, type, number, null, object.contentType(),
                object.bucket(), object.key(), filename, object.sizeBytes(), null);
        return EntityMapper.toData(repository.save(document));
    }

    public DocumentDownload download(int actorId, int documentId) {
        User actor = actor(actorId);
        if (documentId <= 0) { throw new IllegalArgumentException("Document ID must be positive"); }
        BookingDocument document = repository.findDocument(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found"));
        requireRead(actor, booking(document.getBookingId()));
        return new DocumentDownload(EntityMapper.toData(document), storage.get(document.getBucket(), document.getS3ObjectKey()));
    }

    public List<BookingDocumentData> getBookingDocuments(int actorId, int bookingId) {
        User actor = actor(actorId);
        requireRead(actor, booking(bookingId));
        return repository.getBookingDocuments(bookingId).stream().map(EntityMapper::toData).toList();
    }

    private Booking booking(int bookingId) {
        if (bookingId <= 0) { throw new IllegalArgumentException("Booking ID must be positive"); }
        return repository.findBooking(bookingId).orElseThrow(() -> new NoSuchElementException("Booking not found"));
    }

    private User actor(int actorId) {
        if (actorId <= 0) { throw new SecurityException("Authenticated user is required"); }
        return repository.findUser(actorId).orElseThrow(() -> new SecurityException("User not found"));
    }

    private boolean isStaff(User actor) {
        return actor.getRole() == UserRole.STAFF || actor.getRole() == UserRole.ADMIN;
    }

    private void requireRead(User actor, Booking booking) {
        if (!isStaff(actor) && !(actor.getRole() == UserRole.OWNER
                && actor.getUserId().equals(repository.findBookingPet(booking).getOwnerId()))) {
            throw new SecurityException("No access to this booking's documents");
        }
    }
}
