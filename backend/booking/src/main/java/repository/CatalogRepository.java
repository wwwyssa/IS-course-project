package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import model.*;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogRepository {
    @PersistenceContext private EntityManager entityManager;

    public Optional<Room> room(int id) { return Optional.ofNullable(entityManager.find(Room.class, id)); }
    public Optional<RoomCategory> category(int id) { return Optional.ofNullable(entityManager.find(RoomCategory.class, id)); }
    public Optional<AdditionalService> service(int id) { return Optional.ofNullable(entityManager.find(AdditionalService.class, id)); }
    public Optional<PromoCode> promo(int id) { return Optional.ofNullable(entityManager.find(PromoCode.class, id)); }

    public Optional<PromoCode> promo(String code) {
        return entityManager.createQuery("SELECT p FROM PromoCode p WHERE p.code=:code", PromoCode.class)
                .setParameter("code", code).getResultStream().findFirst();
    }

    public List<Room> rooms(Integer categoryId) {
        return entityManager.createQuery("SELECT r FROM Room r WHERE (:category IS NULL OR r.categoryId=:category) ORDER BY r.roomId", Room.class)
                .setParameter("category", categoryId).getResultList();
    }
    public List<RoomCategory> categories() { return entityManager.createQuery("SELECT c FROM RoomCategory c ORDER BY c.categoryId", RoomCategory.class).getResultList(); }
    public List<AdditionalService> services() { return entityManager.createQuery("SELECT s FROM AdditionalService s ORDER BY s.serviceId", AdditionalService.class).getResultList(); }
    public List<PromoCode> promos() { return entityManager.createQuery("SELECT p FROM PromoCode p ORDER BY p.promoId", PromoCode.class).getResultList(); }

    @SuppressWarnings("unchecked")
    public List<Room> available(LocalDate start, LocalDate end, Integer categoryId) {
        return entityManager.createNativeQuery("""
                SELECT r.* FROM public.rooms r
                WHERE r.is_available AND (cast(:category AS integer) IS NULL OR r.category_id=:category)
                  AND NOT EXISTS (SELECT 1 FROM public.bookings b WHERE b.room_id=r.room_id
                    AND b.status IN ('AWAITING_PAYMENT','CONFIRMED','CHECKED_IN')
                    AND NOT (b.status='AWAITING_PAYMENT' AND b.time_pay <= clock_timestamp())
                    AND b.start_date < :end AND b.end_date > :start)
                ORDER BY r.room_id
                """, Room.class).setParameter("start", start).setParameter("end", end)
                .setParameter("category", categoryId).getResultList();
    }

    public BigDecimal quote(LocalDate start, LocalDate end, BigDecimal roomPrice, String items, BigDecimal discount) {
        return (BigDecimal) entityManager.createNativeQuery("""
                SELECT public.calculate_booking_amount(cast(:start AS date), cast(:end AS date), :price,
                  (SELECT coalesce(sum(s.price * x.quantity),0) FROM public.services s
                   JOIN jsonb_to_recordset(cast(:items AS jsonb)) AS x(service_id int, quantity int)
                   ON s.service_id=x.service_id), :discount)
                """).setParameter("start", start).setParameter("end", end).setParameter("price", roomPrice)
                .setParameter("items", items).setParameter("discount", discount).getSingleResult();
    }

    public <T> T insert(T value) { entityManager.persist(value); entityManager.flush(); return value; }
    public void flush() { entityManager.flush(); }
    public void delete(Object value) { entityManager.remove(value); entityManager.flush(); }
}
