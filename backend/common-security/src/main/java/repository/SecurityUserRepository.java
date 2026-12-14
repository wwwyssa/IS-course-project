package repository;

import java.util.Optional;
import model.UserRole;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import security.UserPrincipal;

@Repository
public class SecurityUserRepository {
    private final JdbcTemplate jdbc;

    public SecurityUserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<UserPrincipal> findPrincipal(int id) {
        return jdbc.query("SELECT user_id,role FROM public.users WHERE user_id = ?",
                (row, index) -> new UserPrincipal(row.getInt("user_id"), UserRole.valueOf(row.getString("role"))), id)
                .stream().findFirst();
    }
}
