package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import model.Booking;
import model.DailyReport;
import model.MedicalCard;
import model.Pet;
import model.StoredFile;
import org.springframework.stereotype.Repository;

@Repository
public class FileRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Optional<Pet> findPet(int id) {
        return Optional.ofNullable(entityManager.find(Pet.class, id));
    }

    public Optional<MedicalCard> lockCard(int id) {
        return Optional.ofNullable(entityManager.find(MedicalCard.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<StoredFile> findFile(int id) {
        return Optional.ofNullable(entityManager.find(StoredFile.class, id));
    }

    public Pet findFilePet(StoredFile file) {
        Integer petId;
        if (file.getCardId() != null) {
            petId = entityManager.find(MedicalCard.class, file.getCardId()).getPetId();
        } else {
            DailyReport report = entityManager.find(DailyReport.class, file.getReportId());
            petId = entityManager.find(Booking.class, report.getBookingId()).getPetId();
        }
        return entityManager.find(Pet.class, petId);
    }

    public StoredFile save(StoredFile file) {
        entityManager.persist(file);
        entityManager.flush();
        entityManager.refresh(file);
        return file;
    }

    @SuppressWarnings("unchecked")
    public List<StoredFile> getPetFiles(int petId) {
        return entityManager.createNativeQuery("SELECT * FROM public.get_pet_files(:petId)", StoredFile.class)
                .setParameter("petId", petId)
                .getResultList();
    }
}
