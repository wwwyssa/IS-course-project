package web;

import dto.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import model.BookingStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;
    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping("/quote") public BookingQuote quote(@Valid @RequestBody BookingQuoteRequest request) { return bookings.quote(request); }

    @PostMapping
    public ResponseEntity<BookingDetails> create(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody CreateBookingRequest request) {
        var result = bookings.create(actor, request);
        return ResponseEntity.created(URI.create("/api/bookings/" + result.booking().bookingId)).body(result);
    }
    @GetMapping
    public List<BookingData> list(@AuthenticationPrincipal UserPrincipal actor, @RequestParam(required = false) Integer petId,
                                 @RequestParam(required = false) BookingStatus status, @RequestParam(defaultValue = "50") int limit,
                                 @RequestParam(defaultValue = "0") int offset) { return bookings.list(actor, petId, status, limit, offset); }
    @GetMapping("/{id}") public BookingDetails get(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return bookings.get(actor, id); }
    @PutMapping("/{id}/dates")
    public BookingDetails dates(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody StayDates request) { return bookings.changeDates(actor, id, request); }
    @PutMapping("/{id}/services/{serviceId}")
    public BookingDetails service(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @PathVariable int serviceId,
                                  @Valid @RequestBody ServiceSelection request) {
        if (request.serviceId != serviceId) { throw new IllegalArgumentException("Service IDs differ"); }
        return bookings.setService(actor, id, serviceId, request.quantity);
    }
    @DeleteMapping("/{id}/services/{serviceId}")
    public BookingDetails deleteService(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @PathVariable int serviceId) { return bookings.deleteService(actor, id, serviceId); }
    @PutMapping("/{id}/promo")
    public BookingDetails promo(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody ApplyPromoRequest request) { return bookings.applyPromo(actor, id, request.code); }
    @DeleteMapping("/{id}/promo") public BookingDetails removePromo(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return bookings.removePromo(actor, id); }
    @PostMapping("/{id}/cancel") public BookingDetails cancel(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return bookings.cancel(actor, id); }
    @PostMapping("/{id}/check-in") public BookingDetails checkIn(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return bookings.checkIn(actor, id); }
    @PostMapping("/{id}/check-out") public BookingDetails checkOut(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return bookings.checkOut(actor, id); }
    @PostMapping("/{id}/extensions")
    public ResponseEntity<BookingDetails> extend(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody ExtensionRequest request) {
        var result = bookings.extend(actor, id, request);
        return ResponseEntity.created(URI.create("/api/bookings/" + result.booking().bookingId)).body(result);
    }
}
