package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import model.User;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public Optional<User> findByTelegramId(long id) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.telegramId = :id", User.class)
                .setParameter("id", id).getResultStream().findFirst();
    }

    public Optional<User> findById(int id) { return Optional.ofNullable(entityManager.find(User.class, id)); }

    public User createOrFind(long telegramId, String name, String email, String phone) {
        entityManager.createNativeQuery("INSERT INTO public.users(full_name,email,phone,role,telegram_id) "
                        + "VALUES (:name,:email,:phone,'OWNER',:telegramId) ON CONFLICT (telegram_id) DO NOTHING")
                .setParameter("name", name).setParameter("email", email)
                .setParameter("phone", phone).setParameter("telegramId", telegramId).executeUpdate();
        return findByTelegramId(telegramId).orElseThrow();
    }
}
