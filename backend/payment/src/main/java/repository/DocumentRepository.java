package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import model.Booking;
import model.BookingDocument;
import model.Payment;
import model.Pet;
import model.User;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Optional<User> findUser(int id) {
        return Optional.ofNullable(entityManager.find(User.class, id));
    }

    public Optional<Booking> findBooking(int id) {
        return Optional.ofNullable(entityManager.find(Booking.class, id));
    }

    public Pet findBookingPet(Booking booking) {
        return entityManager.find(Pet.class, booking.getPetId());
    }

    public Optional<Payment> findPayment(int id) {
        return Optional.ofNullable(entityManager.find(Payment.class, id));
    }

    public Optional<BookingDocument> findDocument(int id) {
        return Optional.ofNullable(entityManager.find(BookingDocument.class, id));
    }

    public BookingDocument save(BookingDocument document) {
        entityManager.persist(document);
        entityManager.flush();
        entityManager.refresh(document);
        return document;
    }

    public List<BookingDocument> getBookingDocuments(int bookingId) {
        return entityManager.createQuery("SELECT d FROM BookingDocument d WHERE d.bookingId = :bookingId "
                        + "ORDER BY d.issuedAt DESC, d.documentId DESC", BookingDocument.class)
                .setParameter("bookingId", bookingId)
                .getResultList();
    }
}
