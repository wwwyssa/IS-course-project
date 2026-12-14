package web;

import dto.PaymentData;
import dto.PaymentRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import model.PaymentStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;
    public PaymentController(PaymentService payments) { this.payments = payments; }

    @PostMapping
    public ResponseEntity<PaymentData> create(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody PaymentRequest request) {
        var result = payments.create(actor, request);
        return ResponseEntity.ok().location(URI.create("/api/payments/" + result.paymentId)).body(result);
    }
    @GetMapping("/{id}")
    public PaymentData get(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return payments.get(actor, id); }
    @GetMapping
    public List<PaymentData> list(@AuthenticationPrincipal UserPrincipal actor, @RequestParam int bookingId,
                                 @RequestParam(required = false) PaymentStatus status,
                                 @RequestParam(defaultValue = "50") int limit, @RequestParam(defaultValue = "0") int offset) {
        return payments.list(actor, bookingId, status, limit, offset);
    }
}
