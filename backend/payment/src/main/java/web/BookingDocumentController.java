package web;

import dto.BookingDocumentData;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import model.DocumentType;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import security.UserPrincipal;
import service.DocumentService;

@RestController
@RequestMapping("/api/payments")
public class BookingDocumentController {
    private final DocumentService documents;

    public BookingDocumentController(DocumentService documents) { this.documents = documents; }

    @PostMapping(value = "/bookings/{bookingId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BookingDocumentData> upload(@AuthenticationPrincipal UserPrincipal actor,
            @PathVariable int bookingId, @RequestParam DocumentType documentType,
            @RequestParam String documentNumber, @RequestParam(required = false) Integer paymentId,
            @RequestPart("file") MultipartFile file) throws IOException {
        var saved = documents.upload(actor.userId(), bookingId, paymentId, documentType, documentNumber,
                file.getOriginalFilename(), file.getBytes());
        return ResponseEntity.created(URI.create("/api/payments/documents/" + saved.documentId + "/content")).body(saved);
    }

    @GetMapping("/bookings/{bookingId}/documents")
    public List<BookingDocumentData> list(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int bookingId) {
        return documents.getBookingDocuments(actor.userId(), bookingId);
    }

    @GetMapping("/documents/{documentId}/content")
    public ResponseEntity<StreamingResponseBody> download(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int documentId) {
        var download = documents.download(actor.userId(), documentId);
        String name = download.metadata().originalName == null ? "document-" + documentId + ".pdf" : download.metadata().originalName;
        StreamingResponseBody body = output -> {
            try (download) { download.object().content().transferTo(output); }
        };
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF)
                .contentLength(download.object().sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name, StandardCharsets.UTF_8).build().toString())
                .body(body);
    }
}
