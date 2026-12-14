package service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingExpirationJob {
    private static final Logger log = LoggerFactory.getLogger(BookingExpirationJob.class);
    private final BookingService bookings;
    public BookingExpirationJob(BookingService bookings) { this.bookings = bookings; }

    @Scheduled(fixedDelayString = "${app.booking.expiration-delay:30s}", initialDelayString = "${app.booking.expiration-delay:30s}")
    public void run() {
        try { bookings.expireUnpaid(); }
        catch (RuntimeException failure) { log.error("Could not expire unpaid bookings", failure); }
    }
}
