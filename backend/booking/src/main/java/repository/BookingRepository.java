package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import model.Booking;
import model.BookingServiceItem;
import model.BookingStatus;
import model.Payment;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {
    @PersistenceContext private EntityManager entityManager;

    /** Порядок блокировок совпадает с процедурой пересчёта: таблица услуг, затем бронь.
     * SRX исключает взаимную блокировку при повышении SHARE до записи в booking_services. */
    public void lockPricing() {
        entityManager.createNativeQuery("LOCK TABLE public.booking_services IN SHARE ROW EXCLUSIVE MODE").executeUpdate();
    }

    public Optional<Booking> find(int id) { return Optional.ofNullable(entityManager.find(Booking.class, id)); }

    @SuppressWarnings("unchecked")
    public Optional<Booking> lock(int id) {
        return entityManager.createNativeQuery("SELECT * FROM public.bookings WHERE booking_id=:id FOR NO KEY UPDATE", Booking.class)
                .setParameter("id", id).getResultList().stream().findFirst();
    }

    public List<Booking> list(Integer ownerId, Integer petId, BookingStatus status, int limit, int offset) {
        return entityManager.createQuery("""
                SELECT b FROM Booking b, Pet p WHERE b.petId=p.petId
                  AND (:owner IS NULL OR p.ownerId=:owner) AND (:pet IS NULL OR b.petId=:pet)
                  AND (:status IS NULL OR b.status=:status) ORDER BY b.bookingId DESC
                """, Booking.class).setParameter("owner", ownerId).setParameter("pet", petId)
                .setParameter("status", status).setMaxResults(limit).setFirstResult(offset).getResultList();
    }

    public boolean petOverlaps(int petId, LocalDate start, LocalDate end, int excludedId) {
        Number count = (Number) entityManager.createNativeQuery("""
                SELECT count(*) FROM public.bookings WHERE pet_id=:pet AND booking_id<>:id
                  AND status IN ('AWAITING_PAYMENT','CONFIRMED','CHECKED_IN')
                  AND NOT (status='AWAITING_PAYMENT' AND time_pay <= clock_timestamp())
                  AND start_date < :end AND end_date > :start
                """).setParameter("pet", petId).setParameter("id", excludedId)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        return count.longValue() > 0;
    }

    public boolean roomOverlaps(int roomId, LocalDate start, LocalDate end, int excludedId) {
        Number count = (Number) entityManager.createNativeQuery("""
                SELECT count(*) FROM public.bookings WHERE room_id=:room AND booking_id<>:id
                  AND status IN ('AWAITING_PAYMENT','CONFIRMED','CHECKED_IN')
                  AND start_date < :end AND end_date > :start
                """).setParameter("room", roomId).setParameter("id", excludedId)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        return count.longValue() > 0;
    }

    public boolean hasBlockingPayment(int bookingId) {
        Number count = (Number) entityManager.createNativeQuery("""
                SELECT count(*) FROM public.payments WHERE booking_id=:id
                  AND status IN ('CREATING','PENDING','CANCEL_REQUESTED','SUCCEEDED')
                """).setParameter("id", bookingId).getSingleResult();
        return count.longValue() > 0;
    }

    public OffsetDateTime now() {
        return ((java.time.Instant) entityManager.createNativeQuery("SELECT clock_timestamp()", java.time.Instant.class)
                .getSingleResult()).atOffset(java.time.ZoneOffset.UTC);
    }

    public Booking insert(Booking booking) {
        entityManager.persist(booking); entityManager.flush(); entityManager.refresh(booking); return booking;
    }
    public void insertItem(BookingServiceItem item) { entityManager.persist(item); }
    public void deleteItem(BookingServiceItem item) { entityManager.remove(item); }
    public void flush() { entityManager.flush(); }
    public Booking refresh(Booking booking) { entityManager.flush(); entityManager.refresh(booking); return booking; }

    public List<BookingServiceItem> items(int id) {
        return entityManager.createQuery("SELECT i FROM BookingServiceItem i WHERE i.bookingId=:id ORDER BY i.bookingServiceId", BookingServiceItem.class)
                .setParameter("id", id).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Payment> payments(int id) {
        return entityManager.createNativeQuery("SELECT * FROM public.get_payments(:id, NULL, NULL, NULL, 1000, 0)", Payment.class)
                .setParameter("id", id).getResultList();
    }

    public void recalculate(int id) {
        entityManager.flush();
        entityManager.createNativeQuery("CALL public.recalculate_booking_total(:id)").setParameter("id", id).executeUpdate();
    }
    public void checkOut(int id) {
        entityManager.flush();
        entityManager.createNativeQuery("CALL public.check_out_booking(:id)").setParameter("id", id).executeUpdate();
    }
    public void expire() { entityManager.createNativeQuery("CALL public.expire_bookings()").executeUpdate(); }

}
