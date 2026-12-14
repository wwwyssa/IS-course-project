package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import model.Pet;
import model.User;
import org.springframework.stereotype.Repository;

@Repository
public class PetRepository {
    @PersistenceContext private EntityManager entityManager;

    public Optional<User> findUser(int id) { return Optional.ofNullable(entityManager.find(User.class, id)); }
    public Optional<Pet> find(int id) { return Optional.ofNullable(entityManager.find(Pet.class, id)); }

    @SuppressWarnings("unchecked")
    public Optional<Pet> lock(int id) {
        return entityManager.createNativeQuery("SELECT * FROM public.pets WHERE pet_id=:id FOR NO KEY UPDATE", Pet.class)
                .setParameter("id", id).getResultList().stream().findFirst();
    }

    public List<Pet> list(Integer ownerId, int limit, int offset) {
        return entityManager.createQuery("SELECT p FROM Pet p WHERE (:owner IS NULL OR p.ownerId=:owner) ORDER BY p.petId", Pet.class)
                .setParameter("owner", ownerId).setMaxResults(limit).setFirstResult(offset).getResultList();
    }

    public Pet insert(Pet pet) { entityManager.persist(pet); entityManager.flush(); return pet; }
    public void flush() { entityManager.flush(); }
    public void delete(Pet pet) { entityManager.remove(pet); entityManager.flush(); }
}
