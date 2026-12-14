package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import model.Booking;
import model.Payment;
import model.PaymentStatus;
import model.Pet;
import model.User;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository {
    @PersistenceContext private EntityManager entityManager;

    /** Один ключ сериализуется даже при запросах для разных броней и разных JVM. */
    public void lockIdempotencyKey(String key) {
        entityManager.createNativeQuery("SELECT CAST(pg_advisory_xact_lock(hashtextextended(:key, 91427)) AS text)")
                .setParameter("key", key).getSingleResult();
    }

    public Optional<User> user(int id) { return Optional.ofNullable(entityManager.find(User.class, id)); }
    public Pet pet(int id) { return entityManager.find(Pet.class, id); }
    public Optional<Booking> booking(int id) { return Optional.ofNullable(entityManager.find(Booking.class, id)); }

    @SuppressWarnings("unchecked")
    public Optional<Booking> lockBooking(int id) {
        return entityManager.createNativeQuery("SELECT * FROM public.bookings WHERE booking_id=:id FOR NO KEY UPDATE", Booking.class)
                .setParameter("id", id).getResultList().stream().findFirst();
    }

    public Optional<Payment> find(int id) { return Optional.ofNullable(entityManager.find(Payment.class, id)); }
    public Optional<Payment> byKey(String key) {
        return entityManager.createQuery("SELECT p FROM Payment p WHERE p.idemKey=:key", Payment.class)
                .setParameter("key", key).getResultStream().findFirst();
    }

    public boolean hasBlockingPayment(int bookingId) {
        return entityManager.createQuery("""
                SELECT count(p) FROM Payment p WHERE p.bookingId=:id
                AND p.status IN (model.PaymentStatus.CREATING, model.PaymentStatus.PENDING,
                                 model.PaymentStatus.CANCEL_REQUESTED, model.PaymentStatus.SUCCEEDED)
                """, Long.class).setParameter("id", bookingId).getSingleResult() > 0;
    }

    @SuppressWarnings("unchecked")
    public List<Payment> list(int bookingId, PaymentStatus status, int limit, int offset) {
        return entityManager.createNativeQuery("SELECT * FROM public.get_payments(:id, :status, NULL, NULL, :limit, :offset)", Payment.class)
                .setParameter("id", bookingId).setParameter("status", status == null ? null : status.name())
                .setParameter("limit", limit).setParameter("offset", offset).getResultList();
    }

    public List<Integer> cancellationBookingIds() {
        return entityManager.createQuery("""
                SELECT DISTINCT p.bookingId FROM Payment p, Booking b WHERE p.bookingId=b.bookingId AND
                (p.status=model.PaymentStatus.CANCEL_REQUESTED OR
                 (b.status IN (model.BookingStatus.CANCELLED, model.BookingStatus.EXPIRED) AND
                  p.status IN (model.PaymentStatus.CREATING, model.PaymentStatus.PENDING))) ORDER BY p.bookingId
                """, Integer.class).getResultList();
    }

    /** Сначала всегда блокируется бронь, затем её платежи. */
    @SuppressWarnings("unchecked")
    public List<Payment> lockActivePayments(int bookingId) {
        return entityManager.createNativeQuery("""
                SELECT * FROM public.payments WHERE booking_id=:id
                AND status IN ('CREATING','PENDING','CANCEL_REQUESTED') ORDER BY payment_id FOR UPDATE
                """, Payment.class).setParameter("id", bookingId).getResultList();
    }

    public OffsetDateTime now() {
        return ((java.time.Instant) entityManager.createNativeQuery("SELECT clock_timestamp()", java.time.Instant.class)
                .getSingleResult()).atOffset(ZoneOffset.UTC);
    }

    public Payment insert(Payment payment) { entityManager.persist(payment); return refresh(payment); }
    public void flush() { entityManager.flush(); }
    public Payment refresh(Payment payment) { entityManager.flush(); entityManager.refresh(payment); return payment; }
}
