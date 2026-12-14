package repository;

import dto.PendingMedicalCardData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import model.MedicalCard;
import model.Pet;
import model.User;
import model.VerificationStatus;
import org.springframework.stereotype.Repository;

@Repository
public class MedicalRepository {
    @PersistenceContext private EntityManager entityManager;

    public Optional<User> findUser(int id) { return Optional.ofNullable(entityManager.find(User.class, id)); }
    public Optional<Pet> findPet(int id) { return Optional.ofNullable(entityManager.find(Pet.class, id)); }

    public Optional<MedicalCard> findByPet(int petId) {
        return entityManager.createQuery("SELECT c FROM MedicalCard c WHERE c.petId=:petId", MedicalCard.class)
                .setParameter("petId", petId).getResultList().stream().findFirst();
    }

    /** Такой же порядок блокировки используется при загрузке новой DOCX-версии. */
    public Optional<MedicalCard> lockCard(int id) {
        return Optional.ofNullable(entityManager.find(MedicalCard.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public MedicalCard insert(MedicalCard card) {
        entityManager.persist(card);
        entityManager.flush();
        return card;
    }

    public void flush() { entityManager.flush(); }

    @SuppressWarnings("unchecked")
    public List<PendingMedicalCardData> pending(int limit, int offset) {
        List<Object[]> rows = entityManager.createNativeQuery("SELECT * FROM public.get_pending_medical_cards() ORDER BY card_id")
                .setMaxResults(limit).setFirstResult(offset).getResultList();
        return rows.stream().map(row -> new PendingMedicalCardData(
                ((Number) row[0]).intValue(), ((Number) row[1]).intValue(), (String) row[2], (String) row[3],
                ((Number) row[4]).intValue(), (String) row[5], (String) row[6], VerificationStatus.valueOf((String) row[7]))).toList();
    }

    /** PostgreSQL строит JSONB; наружу передаётся готовый JSON без JPA-прокси. */
    public String history(int petId) {
        return (String) entityManager.createNativeQuery("SELECT CAST(public.get_pet_medical_history(:petId) AS text)", String.class)
                .setParameter("petId", petId).getSingleResult();
    }
}
